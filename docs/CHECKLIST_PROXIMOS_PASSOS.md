# Checklist Operacional — Próximos Passos (Pós-MVP)

Este documento centraliza as tarefas práticas, prioridades e critérios de aceite para a transição do **AppBiT** do estágio de MVP validado para a versão de produção comercial (*Production-Ready*).

---

## 🧭 Visão Geral das Fases

```text
[MVP Concluído v1.0.0]
        │
        ├── Fase 1: Infraestrutura, Estabilidade & Confiabilidade (Curto Prazo)
        ├── Fase 2: Portal do Candidato & Expansão de UX (Médio Prazo)
        ├── Fase 3: Segurança Avançada, Conformidade LGPD & Hardening
        └── Fase 4: Inteligência, Integrações B2B & Validação com o Mercado
```

---

## 📋 Checklist por Fase

### Fase 1 — Infraestrutura, Estabilidade & Nuvem (Curto Prazo: 1 a 2 semanas)
Foco: Garantir que a plataforma esteja 100% disponível para testes e demonstrações corporativas sem atrasos de *cold start*.

- [x] **1.1 Mitigação do Cold Start no Render:**
  - [x] Atualizar cron do workflow [keep-alive.yml](file:///c:/Repositorio/S06-26-AB-Equipe_23/.github/workflows/keep-alive.yml) para ping a cada 14 minutos no backend e frontend web.
  - [ ] Avaliar contratação de plano de instância contínua (ex: Render Starter ou Railway).
- [ ] **1.2 Pipeline de Staging vs Produção:**
  - [x] Criar blueprint independente [render.staging.yaml](../render.staging.yaml), vinculado à branch `develop` e sem configurações padrão do banco.
  - [x] Preparar CI para frontend/Data-BI e workflow E2E manual em staging.
  - [x] Criar o banco Raff `appbit_homolog`, o usuário de runtime `appbit_homolog_app` (leitura/escrita) e o usuário `appbit_homolog_migrator` (migrations), restritos a esse banco.
  - [x] Publicar a branch remota `develop` a partir do commit atual de `main`.
  - [x] Criar o Blueprint `appbit-staging` no Render, vinculado a `develop` e a `render.staging.yaml`.
  - [x] Corrigir as credenciais de runtime/migracao no Render e validar backend, frontend e preflight CORS.
  - [x] Validar login e E2E diretamente no staging: 3 testes e 30 verificacoes em tres viewports.
  - [ ] Criar o GitHub Environment `staging` com URL e credenciais sinteticas e executar o workflow manual.
  - [ ] Proteger branch `main` exigindo aprovação de PR e sucesso em todos os testes do CI.
- [ ] **1.3 Observabilidade & Alertas de Erros:**
  - [ ] Integrar **Sentry** no frontend React para captura de erros de tela em tempo real.
  - [ ] Integrar **Sentry** no Spring Boot para rastreamento de exceções e stack traces não tratados.
  - [x] Preparar SDKs opcionais, sanitização de dados pessoais e variáveis de staging; pendente criar projetos/DSNs e validar eventos no Render.
- [x] **1.4 Testes End-to-End (E2E) no CI:**
  - [x] Adicionar execução do Playwright ([responsive.spec.ts](file:///c:/Repositorio/S06-26-AB-Equipe_23/e2e/responsive.spec.ts)) como job obrigatório no GitHub Actions ([full-mvp-ci.yml](file:///c:/Repositorio/S06-26-AB-Equipe_23/.github/workflows/full-mvp-ci.yml)).


---

### Fase 2 — Produto, Candidatos & Experiência de Uso (Médio Prazo: 2 a 4 semanas)
Foco: Fechar o ciclo bidirecional da plataforma (Recrutador ⟷ Candidato).

- [x] **2.1 Portal do Candidato (Self-Service):**
  - [x] Criar tela pública de cadastro para candidatos ([CadastroCandidato.tsx](file:///c:/Repositorio/S06-26-AB-Equipe_23/frontend/app/pages/Candidato/CadastroCandidato.tsx)).
  - [x] Formulário de preenchimento de perfil: cargo alvo, nível de senioridade, anos de experiência e modalidade de trabalho.
  - [x] Multi-seleção de competências técnicas com chips interativos e adição de tags personalizadas.
  - [x] Associação e persistência automática de skills no banco relacional via backend (`bridge_candidato_skill`).
- [x] **2.2 Consentimento e Privacidade (LGPD do Candidato):**
  - [x] Checkbox obrigatório de aceite dos Termos de Uso e Política de Privacidade na inscrição.
  - [x] Explicação transparente sobre o processo de triagem cega (*Blind Screening*) e proteção de PII.

- [x] **2.3 Paginação Visual e Filtros Avançados no Frontend:**
  - [x] Consumir parâmetros `page` e `size` do [VagaController.java](file:///c:/Repositorio/S06-26-AB-Equipe_23/backend/src/main/java/br/com/appbit/appbit/controllers/VagaController.java) na tela de listagem de vagas.
  - [x] Implementar paginação ou rolagem infinita estruturada na visualização de candidatos da Shortlist.
  - [x] Adicionar filtros por cluster regional, modalidade (remoto/híbrido) e score mínimo.
- [x] **2.4 Ciclo de Feedback do Recrutador (Aprovação/Reprovação):**
  - [x] Modal de aprovação com opção de inclusão de anotações internas pelo recrutador.
  - [x] Botão de reprovação com coleta do motivo principal (ex: *fit técnico*, *salário*, *localidade*).

---

### Fase 3 — Segurança, Conformidade & Performance (Médio Prazo)
Foco: Adequação a normas corporativas rigorosas e proteção contra vazamento de dados sensíveis.

- [x] **3.1 Criptografia em Repouso de Dados Pessoais (PII):**
  - [x] Aplicar AES-256-GCM via `@Convert` a nome, e-mail, telefone, CPF e LinkedIn do candidato.
  - [x] Exigir chave mestra (`ENCRYPTION_KEY`) fora do código e manter leitura dos dados legados.
- [x] **3.2 Rate Limiting e Proteção contra Abuso:**
  - [x] Limitar `POST /login` a 10 e `POST /match` a 30 requisições por minuto e por endereço IP.
  - [x] Configurar CSP, HSTS, `X-Content-Type-Options` e `X-Frame-Options` nas respostas do backend.
  - [ ] Usar armazenamento compartilhado para os limites antes de escalar para múltiplas instâncias.
- [x] **3.3 Gestão de Direitos do Titular (LGPD):**
  - [x] Permitir que o candidato autenticado solicite anonimização pelo próprio portal (`DELETE /candidato/me`).
  - [x] Desativar a conta, remover dados diretos e skills, e limpar texto livre associado ao histórico.
- [ ] **3.4 Cache Distribuído com Redis:**
  - [x] Preparar configuração condicional do `RedisCacheManager` e cache `esgInsights` com TTL de 10 minutos.
  - [ ] Criar banco Upstash Free, configurar `SPRING_DATA_REDIS_URL` no staging e validar chamadas/cache remoto; produção permanece fora do escopo.

---

### Fase 4 — Inteligência, Métricas & Validação B2B (Longo Prazo)
Foco: Diferencial competitivo, validação comercial e geração de receita.

- [ ] **4.1 Testes Piloto com Empresas Parceiras:**
  - [ ] Selecionar de 3 a 5 empresas ou equipes de recrutamento em Florianópolis/SC para programa Beta.
  - [ ] Rodar vagas reais utilizando a shortlist da plataforma.
  - [ ] Coletar métricas de NPS (Net Promoter Score) e tempo médio até a contratação.
- [ ] **4.2 Notificações Transacionais:**
  - [ ] Disparo automático de e-mail (Resend, SendGrid ou Amazon SES) ao candidato quando seu perfil for selecionado para entrevista.
  - [ ] Lembretes de mentorias e eventos corporativos para mentores e inscritos.
- [ ] **4.3 Motor de Matching Semântico Avançado:**
  - [ ] Implementar busca vetorial com embeddings de IA (ex: OpenAI / Gemini / pgvector) para análise semântica de currículos vs descrição de vagas.
- [ ] **4.4 Exportação de Relatórios de Compliance ESG:**
  - [ ] Geração e download em PDF/XLSX dos indicadores de diversidade e conectividade para relatórios anuais de sustentabilidade das empresas.

---

## 📊 Quadro de Acompanhamento Operacional

| ID | Item | Fase | Prioridade | Responsável | Status | Critério de Aceite (DoD) |
|---|---|---|---|---|---|---|
| **OP-01** | Ajustar Ping / Keep-Alive de 14 min | Fase 1 | 🔴 Alta | DevOps | `[x] Concluído` | Workflow atualizado a cada 14 min para backend e frontend web. |
| **OP-02** | Configurar Sentry no Front e Back | Fase 1 | 🔴 Alta | Fullstack | `[ ] Pendente` | SDKs e sanitização preparados; falta cadastrar DSNs do staging e validar alertas com stack trace. |
| **OP-03** | Implementar execução Playwright no CI | Fase 1 | 🟡 Média | QA / DevOps | `[x] Concluído` | Workflow `full-mvp-ci.yml` executa frontend, backend, Data/BI e E2E; a execução #127 terminou com sucesso. |
| **OP-13** | Obter resultado final da suíte Playwright | Fase 1 | 🟡 Média | QA / DevOps | `[x] Concluído` | 3 testes passaram em 390x844, 768x1024 e 1366x768, cobrindo 30 verificações. |
| **OP-14** | Corrigir CORS do backend publicado | Fase 1 | 🔴 Alta | Backend / DevOps | `[x] Concluído` | Deploy validado por preflight `200` em `http://127.0.0.1:5173`. |
| **OP-15** | Resolver vulnerabilidade JJWT | Fase 1 | 🔴 Alta | Backend | `[ ] Bloqueado` | Revalidado em 30/12/2026: alerta Dependabot #61 continua aberto e alto; `jjwt-impl:0.12.6` está na faixa afetada (até 0.13.0), sem versão corrigida publicada. O código atual valida JWS com `parseSignedClaims`; não foi encontrado uso de JWE. Aguardar correção upstream e reavaliar. |
| **OP-16** | Confirmar ambiente e backups da Raff | Fase 1 | 🔴 Alta | DevOps / Infra | `[x] Concluído` | Raff confirmou o banco isolado de homologação e backups automáticos abrangendo os bancos da instância; deploy e healthcheck do Render validados em OP-17. |
| **OP-17** | Validar deploy do staging no Render | Fase 1 | 🔴 Alta | DevOps / Backend | `[x] Concluído` | Deploy `e5ab780` Live; `/actuator/health` retornou `UP`, frontend respondeu e o preflight CORS para `/login` retornou HTTP 200. |
| **OP-18** | Validar login e E2E no staging | Fase 1 | 🔴 Alta | QA / DevOps | `[x] Concluído` | Execução Playwright contra staging: 3/3 testes, 30/30 verificações, sem overflow, erros de console ou requisições falhas. O workflow do GitHub ainda depende do Environment `staging`. |
| **OP-19** | Ativar Redis no staging | Fase 3 | 🟡 Média | Backend / DevOps | `[ ] Pendente` | Banco Upstash Free provisionado; `SPRING_DATA_REDIS_URL` configurada no Render; cache distribuído validado. |

| **OP-04** | Tela de Cadastro de Candidatos | Fase 2 | 🔴 Alta | Fullstack | `[x] Concluído` | Candidato cadastra perfil público com skills e recebe ID anônimo. |
| **OP-05** | Checkbox de Termos e LGPD | Fase 2 | 🔴 Alta | Fullstack | `[x] Concluído` | Consentimento explícito e banner de Blind Screening integrados. |

| **OP-06** | Paginação no Frontend de Vagas | Fase 2 | 🟡 Média | Frontend | `[x] Concluído` | Listagem consome `GET /vagas?page=X&size=Y` com navegação visual fluida. |
| **OP-07** | Motivo de Rejeição na Shortlist | Fase 2 | 🟡 Média | Fullstack | `[x] Concluído` | Ação de reprovação salva motivo no banco para análise de melhoria. |
| **OP-08** | Criptografia AES-256-GCM de PII | Fase 3 | 🔴 Alta | Backend | `[x] Concluído` | PII cifrada em `dim_candidato`; chave externa obrigatória e dados legados legíveis. |
| **OP-09** | Rate Limiting em Login e Match | Fase 3 | 🟡 Média | Backend | `[x] Concluído` | `POST /login` (10/min) e `POST /match` (30/min) por IP retornam HTTP 429 ao exceder; compartilhamento entre instâncias segue pendente. |
| **OP-10** | Piloto com 3 empresas parceiras | Fase 4 | 🔴 Alta | Produto / PO | `[ ] Pendente` | Ao menos 3 processos seletivos reais executados e avaliados na plataforma. |
| **OP-11** | Envio de E-mails Transacionais | Fase 4 | 🟡 Média | Backend | `[ ] Pendente` | Candidato aprovado recebe e-mail automático com instruções da vaga. |
| **OP-12** | Exportação de Relatório ESG em PDF | Fase 4 | 🟢 Baixa | Fullstack | `[ ] Pendente` | Recrutador baixa PDF com gráficos e dados regionais de diversidade. |

---

## 💡 Como Usar Este Checklist no Dia a Dia

1. **Nas Dailies e Sprints:**
   - Atualizar o status de `[ ] Pendente` para `[ ] Em Andamento` e, após aprovação em PR, marcar `[x] Concluído`.
2. **Ao Criar uma Pull Request (PR):**
   - Referenciar o código do item (ex: `Fixes #OP-01 - Ajuste de Keep-Alive`) para rastreabilidade direta.
3. **Critério de Conclusão (Definition of Done):**
   - Um item só deve ser marcado como `[x]` se tiver código testado localmente, suite de CI aprovada e documentação atualizada.
