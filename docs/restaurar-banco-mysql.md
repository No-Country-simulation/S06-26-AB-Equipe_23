# Restaurar o banco MySQL do App BiT

Este guia descreve como restaurar o dump logico do MySQL em um novo servico MySQL, validar os dados e depois apontar o backend do Render para o destino.

O procedimento de backup segue as recomendacoes do Aiven para `--single-transaction` e `--set-gtid-purged=OFF`. A restauracao abaixo usa o MySQL Workbench para facilitar o processo no Windows.

## Arquivo de backup

Use o arquivo mais recente gerado com `mysqldump` e com a opcao `--set-gtid-purged=OFF`. A exportacao so deve ser considerada concluida quando o comando terminar com codigo `0` e o arquivo tiver tamanho maior que zero.

O arquivo pode conter dados pessoais. Mantenha-o em local privado, nao o envie para o repositorio Git e nao o compartilhe por canais publicos. Preserve uma segunda copia segura antes de iniciar a restauracao.

## Requisitos

- Um destino que aceite MySQL; prefira MySQL 8.4, a mesma versao do Aiven de origem.
- Acesso ao host, porta, schema, usuario e senha do banco de destino.
- Certificado CA do destino, se o provedor exigir conexao TLS.
- MySQL Workbench instalado.
- Acesso de rede do computador ao MySQL de destino. Se o provedor usar allowlist de IP, autorize temporariamente o IP de origem da importacao e remova a autorizacao temporaria depois.
- A chave `ENCRYPTION_KEY` atualmente configurada no Render. Sem a mesma chave, o backend pode nao conseguir descriptografar os dados protegidos.

O dump e especifico para MySQL. Nao o restaure diretamente em PostgreSQL, SQLite ou outro banco sem compatibilidade MySQL. O arquivo contem as tabelas e os dados do schema exportado, mas nao cria o schema de destino.

## Restaurar usando MySQL Workbench

1. Confirme que o servico de destino esta ativo e que os dados de conexao sao do destino, nao do Aiven de origem. O host deve ser o endereco fornecido pelo provedor, nao `localhost`.
2. No MySQL Workbench, crie uma conexao para o destino com host, porta e usuario do provedor. Configure SSL/TLS conforme exigido pelo provedor e indique o certificado CA, se necessario.
3. Conecte-se e confirme que selecionou o servico de destino.
4. Crie um schema vazio chamado `appbit`, ou use o schema vazio que o provedor ja criou. Se o usuario do banco nao puder criar schemas, solicite ao provedor/administrador um schema vazio.
5. Selecione **Server > Data Import/Restore**.
6. Escolha **Import from Self-Contained File** e selecione o dump final, por exemplo `appbit-backup-final-AAAAmmdd-HHMMSS.sql`.
7. Em **Default Target Schema**, selecione `appbit` (ou o schema vazio escolhido).
8. Inicie a importacao (**Start Import**) e aguarde a conclusao. Verifique a aba de progresso e as mensagens de importacao antes de continuar.

O dump pode incluir comandos `DROP TABLE IF EXISTS`. **Nao o importe sobre um schema que contenha dados que voce deseja manter.** Prefira sempre um schema vazio. Se uma importacao falhar, nao a repita sobre um schema parcialmente preenchido sem antes entender o erro; crie outro schema vazio para um novo teste.

## Validar antes da troca

1. No Workbench, atualize a lista de schemas e confirme que `appbit` contem tabelas e registros esperados.
2. Confira que as tabelas de aplicacao e `flyway_schema_history` foram importadas. Nao remova nem recrie manualmente o historico do Flyway.
3. Configure uma instancia de teste do backend para apontar ao destino e mantenha a `ENCRYPTION_KEY` original. Teste login e fluxos que leem dados protegidos.
4. Verifique `/actuator/health` e os logs do backend. Confirme que o backend conectou ao destino e que o Flyway nao reportou falha.
5. Se o provedor exigir TLS, use `DB_SSL_MODE=REQUIRED`.

O backend executa as migrations Flyway durante a inicializacao. Restaure o dump antes de iniciar ou apontar o backend para o schema de destino, para que as migrations existentes acompanhem os dados importados.

## Trocar o backend do Render

Somente depois de validar a restauracao:

1. No Render, abra o servico backend e edite as variaveis de ambiente:
   - `DB_HOST_APPBIT`
   - `DB_PORT_APPBIT`
   - `DB_NAME_APPBIT`
   - `DB_USER_APPBIT`
   - `DB_PASSWORD_APPBIT`
   - `DB_SSL_MODE`
2. Configure-as com os valores do destino. Defina `DB_NAME_APPBIT` para o schema restaurado e `DB_SSL_MODE=REQUIRED` se o provedor exigir TLS.
3. **Mantenha a `ENCRYPTION_KEY` atual.** Nao gere uma chave nova durante a migracao.
4. Reinicie ou faca deploy do backend e valide `/actuator/health`, login e operacoes principais.
5. Mantenha o banco de origem e o arquivo de backup ate confirmar que o app esta funcionando no destino e que os dados estao completos.

Nao coloque senhas, certificados privados ou valores de variaveis de ambiente neste repositorio.

## Referencia oficial

- [Backup e restauracao do Aiven MySQL com mysqldump ou mydumper](https://aiven.io/docs/products/mysql/howto/migrate-database-mysqldump)
