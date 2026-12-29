# Relatório de atividades — App BiT

**Data:** 28/12/2026

**Repositório:** `No-Country-simulation/S06-26-AB-Equipe_23`

**Branch:** `main`

## Banco de dados e Raff

- O dump MySQL final foi restaurado no banco hospedado pela Raff, no schema `defaultdb`.
- A restauração foi confirmada com 16 tabelas e contagens de referência de 10 candidatos, 4 vagas, 19 skills e 28 relações candidato-skill.
- O backend do Render conectou ao MySQL 8.4 da Raff; o Flyway encontrou o schema na versão 14 e atualizado, e o health check retornou `UP`.
- As credenciais não foram incluídas no repositório. O dump contém dados da aplicação e deve permanecer em armazenamento privado.
- **Escopo:** a atividade validada foi a restauração do dump. Não foi verificada nem configurada uma política de backup automático da Raff.
- **Atenção ao ambiente:** o log de deploy consultado indicava a branch `main`. Como a intenção era usar homologação sem afetar o site, confirme no painel do Render se o serviço e as variáveis do banco Raff estão no ambiente desejado. O log, isoladamente, não identifica se o serviço é produção ou homologação.

O procedimento reutilizável de restauração está em [restaurar-banco-mysql.md](./restaurar-banco-mysql.md).

## Melhorias visuais

- Corrigida a aparência do seletor de vaga ativa e ajustados elementos do cabeçalho da shortlist.
- Reorganizados os filtros da shortlist com layout responsivo, rótulos associados aos campos e ação de limpar filtros mais evidente.
- Lint e build do frontend passaram após essas alterações.

Commits publicados: `f14abbc` e `5219fec`.

## Dependências e segurança

- Atualizado o lockfile para corrigir os avisos de dependências npm encontrados naquela revisão; `npm audit`, lint e build passaram.
- Na revisão de 28/12, permanecia aberto um alerta alto do JJWT (`GHSA-j78m-9g88-c867` / alerta #61), sem versão corrigida indicada pelo GitHub naquele momento. O alerta foi mantido aberto; seu estado atual não foi reconsultado para este relatório.

Commit publicado: `5f94abf`.

## Health check do backend

- O endpoint de health continua disponível e informa o status geral, sem expor detalhes ou componentes internos.
- O teste de contrato de privacidade foi atualizado. Os 11 testes focados passaram antes da publicação.
- O commit foi publicado e o deploy do backend terminou com sucesso; a verificação posterior retornou `UP`.

Commit publicado: `26fc4bd`.

## Testes E2E e estado da validação

- O Chromium compatível com a versão instalada do Playwright foi baixado para o cache local, com autorização; não houve alteração de dependências do projeto.
- Build e lint passaram na validação standalone.
- A evidência gerada pela suíte registra **30 de 30 verificações rota/resolução aprovadas**, em `390x844`, `768x1024` e `1366x768`, sem overflow horizontal, erros de console ou requisições falhas.
- **Limitação:** o executor da validação excedeu o tempo limite durante a etapa de testes e gravou o resultado como incompleto. Portanto, apesar das verificações registradas como aprovadas, não há confirmação formal de que o processo Playwright terminou com sucesso. O E2E deve ser considerado pendente até uma execução que retorne o resultado final.

A evidência histórica das 30 combinações de rota/resolução está em [docs/validacao/responsividade](./validacao/responsividade/). Os registros antigos também foram classificados no [índice de validação](./validacao/README.md) para evitar que sejam confundidos com uma validação atual da `main`.

Atualização de 29/12/2026: o bloqueio CORS foi corrigido e publicado. A execução Playwright final terminou com 3 testes aprovados, cobrindo 30 verificações em todos os viewports. Consulte o [relatório E2E atualizado](./validacao/relatorio-e2e-2026-12-29.md).

## Publicação e itens pendentes

Os commits `f14abbc`, `5219fec`, `5f94abf` e `26fc4bd` já estavam sincronizados com `origin/main` antes deste relatório.

1. Confirmar no Render se o serviço que usa Raff é de homologação ou produção e se a troca de banco corresponde ao ambiente desejado.
2. ~~Reexecutar os E2E até obter um resultado final do Playwright.~~ **Concluído em 29/12/2026: CI #127 passou em backend, frontend, Data/BI e Playwright.**
3. Consultar o estado atual do alerta JJWT no GitHub.
4. Se a necessidade ainda for configurar backups automáticos na Raff, confirmar a cobertura e a retenção disponíveis no plano e ativar/verificar essa política no painel. A restauração do dump não comprova que backups recorrentes estejam configurados.
