# Deploy no Render

Este projeto ja esta preparado para deploy com o arquivo render.yaml na raiz.

## O que foi preparado

- Backend (Spring Boot) como Web Service Docker
- Frontend (Vite/React) como Static Site
- Rewrite SPA para index.html
- Healthcheck no backend em /actuator/health
- Porta dinamica no backend via variavel PORT

## Arquivos relevantes

- render.yaml
- render.staging.yaml
- backend/Dockerfile
- [Restaurar o banco MySQL](restaurar-banco-mysql.md)

## Homologacao isolada

O arquivo `render.staging.yaml` define servicos separados para homologacao e acompanha
somente a branch `develop`. Ele nao altera o blueprint de producao (`render.yaml`).

Quando nao houver orcamento para provisionar um segundo servidor MySQL, use o mesmo
servidor da Raff em um schema separado, como o `appbit_homolog` ja criado. Esta e uma
isolamento por schema, nao por infraestrutura: a aplicacao deve usar credenciais,
dados, variaveis e URLs exclusivos da homologacao. Os dois ambientes nao devem compartilhar
credenciais, secrets de JWT/cifragem ou contas com dados reais.

Na instancia Raff atual, o banco `appbit_homolog` esta vazio e o usuario
`appbit_homolog_app` tem permissao de leitura e escrita somente nele. A conta
`appbit_homolog_migrator` tem a role `Owner (migrations)` somente nesse banco; o backend
usa essa conta para Flyway e mantem a conta de runtime com menos privilegios. O banco
`defaultdb` e as credenciais de producao nao foram alterados.

O modelo mais seguro e o seguinte:

- Produção: host Raff + schema `defaultdb` ou o schema atualmente usado.
- Homologação: mesmo host/porta Raff + schema exclusivo `appbit_homolog`.
- O frontend e o backend de staging possuem URLs próprias.
- O banco de staging contém somente dados sintéticos e uma conta de teste dedicada.
- Alteracoes destrutivas nunca são executadas contra o schema de produção.

### Estado atual e passos restantes

O Blueprint `appbit-staging` ja foi criado para a branch `develop`, sem alterar os
servicos de producao. O primeiro deploy do backend falhou com MySQL 1045 (`Access denied`)
para `appbit_homolog_app`. Isso indica falha de autenticacao/conexao da conta de runtime;
nao e a falha de permissao DDL do Flyway. O usuario migrador separado trata o requisito
de DDL assim que a conexao de runtime estiver corrigida.

1. Mantenha a branch `develop` atualizada com as alteracoes destinadas a homologacao e
   confirme no Blueprint que os servicos continuam ligados a `develop`.
2. Configure `DB_HOST_APPBIT`, `DB_PORT_APPBIT`, `DB_NAME_APPBIT`, `DB_USER_APPBIT`,
   `DB_PASSWORD_APPBIT`, `DB_MIGRATION_PASSWORD_APPBIT` e `DB_SSL_MODE` no backend de
   staging. O Blueprint define `DB_MIGRATION_USER_APPBIT=appbit_homolog_migrator`.
   Use o banco `appbit_homolog` e a conta de runtime `appbit_homolog_app`; insira as
   senhas de runtime e migracao diretamente nos campos secretos do Render. Nao as coloque
   no repositorio ou no chat. Reinsira a senha de runtime a partir do gerenciador para
   corrigir o 1045.
3. Se o Render gerar URLs diferentes das declaradas no blueprint, atualize
   `APP_FRONTEND_URL`, `APP_CORS_ALLOWED_ORIGINS` no backend e `VITE_API_URL` no frontend
   com as URLs efetivas; faca novo deploy do frontend apos alterar `VITE_API_URL`.
4. Valide `/actuator/health` e o fluxo de login. A primeira inicializacao executa Flyway
   apenas no banco de staging.
5. Crie o GitHub Environment `staging` com `STAGING_FRONTEND_URL` e credenciais sinteticas
   para o workflow E2E manual.

O Render pode cobrar por recursos fora do plano gratuito; confira o plano e os custos
antes de confirmar o Blueprint. A homologacao nao deve receber uma copia de dados
pessoais de producao. Use apenas contas e dados sinteticos.

### CI e testes E2E de staging

- `.github/workflows/staging-ci.yml` roda frontend e Data/BI em pushes e PRs para
  `develop`. O workflow backend existente tambem valida alteracoes em `backend/`.
- `.github/workflows/staging-e2e.yml` roda manualmente pelo GitHub Actions, contra a
  URL publicada da homologacao, sem iniciar o servidor local nem atingir a API de producao.
- Ao disparar o workflow manual, selecione a branch `develop`.
- Crie o GitHub Environment `staging` e configure a variavel `STAGING_FRONTEND_URL` e os
  secrets `STAGING_TEST_EMAIL` e `STAGING_TEST_PASSWORD` para uma conta de teste criada
  exclusivamente no banco de staging.

O rate limiter atual e mantido na memoria da instancia; para escalar staging ou producao
para varias instancias, use armazenamento compartilhado e confie em cabecalhos de proxy
somente depois de configurar o proxy de forma confiavel.

## Passo a passo

1. Suba o repositorio no GitHub com as alteracoes.
2. No Render, clique em New + e selecione Blueprint.
3. Escolha o repositorio e confirme o arquivo render.yaml.
4. Antes do primeiro deploy, ajuste os env vars sensiveis:
   - DB_HOST_APPBIT
   - DB_NAME_APPBIT
   - DB_USER_APPBIT
   - DB_PASSWORD_APPBIT
5. Ajuste APP_CORS_ALLOWED_ORIGINS para a URL real do frontend no Render.
6. Ajuste VITE_API_URL para a URL real do backend no Render.
7. Rode o deploy.

## Variaveis de ambiente obrigatorias

### Backend

- DB_HOST_APPBIT: host do MySQL
- DB_PORT_APPBIT: porta do MySQL (default 3306)
- DB_NAME_APPBIT: schema da aplicacao
- DB_USER_APPBIT: usuario do banco
- DB_PASSWORD_APPBIT: senha do banco
- DB_MIGRATION_USER_APPBIT e DB_MIGRATION_PASSWORD_APPBIT: credenciais do Flyway; opcionais
  em ambientes existentes (sem elas, o Flyway usa as credenciais de runtime).
- DB_SSL_MODE: DISABLED ou REQUIRED conforme seu provedor
- JWT_SECRET: segredo JWT (32+ caracteres)
- JWT_EXPIRATION_MS: 86400000
- ENCRYPTION_KEY: chave aleatoria obrigatoria para criptografia AES-256-GCM
- GOOGLE_CLIENT_ID e GOOGLE_CLIENT_SECRET: credenciais OAuth do Google (necessarias para habilitar login Google)
- APP_FRONTEND_URL: URL publica do frontend, usada no retorno do OAuth
- APP_CORS_ALLOWED_ORIGINS: URL publica do frontend

### Frontend

- VITE_API_URL: URL publica do backend

## Login com Google

Para habilitar o login Google, configure `GOOGLE_CLIENT_ID` e `GOOGLE_CLIENT_SECRET`
nas variaveis de ambiente do servico backend no Render. Cadastre no Google Cloud Console
o URI de redirecionamento autorizado:

`https://appbit-backend-0v3u.onrender.com/login/oauth2/code/google`

Mantenha `APP_FRONTEND_URL` apontando para a URL publica do frontend. As credenciais
devem ser configuradas diretamente no Render, nunca commitadas no repositorio.

## Checklist rapido

- Backend retornando 200 em /actuator/health
- Frontend carregando sem erro de CORS
- Login funcionando no endpoint /login
- API acessivel via VITE_API_URL

## Observacoes

- O Render nao oferece MySQL nativo neste fluxo. Use um MySQL externo.
- Se seu provedor exigir SSL, altere DB_SSL_MODE para REQUIRED.
- O backend usa Flyway e aplicara migrations automaticamente no startup.
