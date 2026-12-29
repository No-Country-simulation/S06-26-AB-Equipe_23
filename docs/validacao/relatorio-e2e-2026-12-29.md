# Relatorio de revalidacao E2E - 29/12/2026

## Resultado

**PENDENTE.** A suite Playwright nao concluiu formalmente uma execucao bem-sucedida.

## Evidencias

- Frontend Vite iniciado em `127.0.0.1:5173`.
- Health check do backend de deploy retornou `200`, com status geral `UP`.
- Login direto no backend respondeu `200` com token valido.
- Suite Playwright iniciou nos tres viewports, mas ficou bloqueada na etapa de login em 390x844.
- Diagnostico do navegador confirmou bloqueio CORS entre `http://127.0.0.1:5173` e `https://appbit-backend-0v3u.onrender.com`.
- Os testes bloqueados foram interrompidos para evitar repeticoes do mesmo bloqueio nos demais viewports.

## Correcao aplicada no repositorio

- O `CorsConfig` passou a aceitar explicitamente origens locais com porta:
  - `http://localhost:*`
  - `http://127.0.0.1:*`
- Mantidas as origens do Vercel e Render ja previstas.
- O filtro de CORS do Spring Security recebeu uma `CorsConfigurationSource` explicita, alem da configuracao MVC.
- Suite backend completa: **80 testes aprovados**, sem falhas ou erros.

## Pendencias externas

- Publicar/deployar a correcao CORS no backend do Render.
- Confirmar o valor de `APP_CORS_ALLOWED_ORIGINS` no ambiente publicado.
- Reexecutar Playwright apos o deploy e registrar o resultado final `passed`.
- Confirmar no painel do Render se Raff corresponde a homologacao ou producao e se backups recorrentes estao habilitados.
- Autenticar o `gh` localmente para consultar o estado atual do alerta JJWT identificado anteriormente.
