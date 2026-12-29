# Validacao da plataforma AppBiT

Este diretorio concentra a evidência historica de validacao. Os documentos podem registrar uma branch e uma data que nao representam mais o estado atual da `main`.

## Relacao oficial dos documentos

| Documento | Periodo / escopo | Uso atual |
|---|---|---|
| [baseline.md](baseline.md) | Linha de base de 10/07/2026 | Historico: origem, problemas conhecidos e comandos usados naquela revisao |
| [revisao-commits-hardening.md](revisao-commits-hardening.md) | Revisao dos commits de hardening | Historico: auditoria dos commits existentes no lote de julho |
| [relatorio-final-hardening-2026-07-10.md](relatorio-final-hardening-2026-07-10.md) | Resultado local de 10/07/2026 | Historico: veredito daquela branch; nao substitui uma execucao na branch atual |
| [responsividade/README.md](responsividade/README.md) | Capturas de responsividade de 10/07/2026 | Evidencia pontual das 30 combinacoes; nao comprova sozinho uma execucao Playwright formal concluida |
| [../relatorio-atividades-2026-12-28.md](../relatorio-atividades-2026-12-28.md) | Atividades consolidadas de 28/12/2026 | Fonte atual para banco, visual, dependencias, health check e pendencias |
| [relatorio-e2e-2026-12-29.md](relatorio-e2e-2026-12-29.md) | Revalidacao Playwright de 29/12/2026 | Resultado atual concluido: CORS corrigido, CI #127 verde e 30 verificacoes aprovadas |

## Regra de leitura

- **Aprovado em rotas/testes individuais** significa que a combinacao capturada passou nos checks registrados.
- **E2E concluido** somente pode ser declarado quando o comando Playwright terminar no estado final `passed`, sem timeout externo ou interrupcao do executor.
- **Implementado no CI** nao significa que uma ultima execucao tenha sido aprovada.
- Qualquer resultado novo deve atualizar o documento correspondente e este indice, com data, branch, commit e limitacoes observadas.
