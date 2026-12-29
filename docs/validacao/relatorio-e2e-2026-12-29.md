# Relatorio de revalidacao E2E - 29/12/2026

## Resultado

**CONCLUIDO.** A suite Playwright terminou com `passed` nos tres viewports.

## Evidencias

- Frontend Vite iniciado em `127.0.0.1:5173`.
- Health check do backend de deploy retornou `200`, com status geral `UP`.
- Login direto no backend respondeu `200` com token valido.
- Diagnostico inicial confirmou bloqueio CORS entre `http://127.0.0.1:5173` e `https://appbit-backend-0v3u.onrender.com`.
- O preflight publicado passou com `200` e o header `Access-Control-Allow-Origin` correto.
- A suite final passou em 390x844, 768x1024 e 1366x768: 3 testes, 30 combinacoes de rota/resolucao, 0 falhas.
- A execucao CI #127 terminou com sucesso em backend, frontend, Data/BI e Playwright no commit `f060012`.
- Evidencias atualizadas em `docs/validacao/responsividade/` e resultado estruturado em `results.json`.
- A CI identificou duas fragilidades corrigidas no workflow e no teste: o teste de privacidade deixou de depender de uma quantidade fixa de candidatos e o Playwright passou a aguardar o Vite antes da execucao.
- O Playwright passou a localizar o primeiro card de vaga pelo titulo visivel, pois a classe CSS interna nao compoe o contrato de selecao da interface.

## Correcao aplicada no repositorio

- O `CorsConfig` passou a aceitar explicitamente origens locais com porta:
  - `http://localhost:*`
  - `http://127.0.0.1:*`
- Mantidas as origens do Vercel e Render ja previstas.
- O filtro de CORS do Spring Security recebeu uma `CorsConfigurationSource` explicita, alem da configuracao MVC.
- Suite backend completa: **80 testes aprovados**, sem falhas ou erros.

## Pendencias externas

- Confirmar o valor de `APP_CORS_ALLOWED_ORIGINS` no painel do Render e manter as origens da plataforma.
- Confirmar no painel do Render qual schema da Raff corresponde a producao e qual schema deve ser usado por homologacao.
- Configurar um schema de homologacao exclusivo no servidor Raff disponivel, ou, se isso nao for permitido pelo plano, manter a homologacao em ambiente local com dados sinteticos.
- Confirmar se backups recorrentes estao habilitados no servidor Raff e qual a retencao disponivel.
- O alerta JJWT GHSA-j78m-9g88-c867/CVE-2026-142242 permanece aberto; o advisory informa que todas as versoes ate 0.13.0 sao afetadas e que nao existe versao corrigida publicada.
