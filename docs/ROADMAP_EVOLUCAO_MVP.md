# Roadmap de Evolução Técnica — Do MVP para Produção

Este documento detalha o planejamento das melhorias arquiteturais, de infraestrutura e de produto necessárias para elevar o **AppBiT** do estado atual de MVP (Produto Mínimo Viável) para um produto comercial estável, seguro e escalável (*Production-Ready*).

---

## 1. Segurança e Hardening Corporativo
Para atender às exigências de segurança de grandes empresas (B2B) e conformidade legal:

- `[x]` **Autenticação com Chaves Assimétricas (JWKS):**
  - **O quê:** Migrar a assinatura de tokens JWT de chave simétrica (chave compartilhada) para chaves pública/privada (RSA ou ECDSA).
  - **Como:** O backend assina o token com a chave privada, e o frontend (ou outros microsserviços) valida o token usando a chave pública exposta em uma rota pública padronizada `/.well-known/jwks.json`.
- `[x]` **Criptografia de Dados Pessoais (Conformidade LGPD):**
  - **O quê:** Garantir que informações de identificação pessoal (PII) dos candidatos (como CPF, e-mail, telefone e nome completo) não fiquem salvas em texto claro no banco de dados.
  - **Como:** Implementar criptografia simétrica AES-256 transparente na camada do JPA (utilizando conversores Hibernate `@Convert(AttributeConverter.class)` ou Spring Data JPA Encryption).
- `[x]` **Integração com Provedores de Identidade (SSO/OAuth2):**
  - **O quê:** Permitir que recrutadores façam login usando contas corporativas existentes (Google Workspace / Google Identity).
  - **Como:** Integrado via `spring-boot-starter-oauth2-client` com persistência de sessão e estado OAuth2 via cookies HttpOnly (`HttpCookieOAuth2AuthorizationRequestRepository`), retorno gracioso via `OAuth2SuccessHandler` e callback no frontend (`/oauth2/redirect`).

---

## 2. Escalabilidade e Performance (Alta Escala)
Garantir estabilidade à medida que o número de vagas e candidatos crescer:

- `[x]` **Paginação Nativa de APIs:**
  - **O quê:** Evitar que rotas de listagem de candidatos e vagas retornem milhares de registros de uma só vez, o que causa estouro de memória e lentidão.
  - **Como:** Refatorar as assinaturas dos Controllers e Repositories do Spring Data JPA para aceitar parâmetros `Pageable` e retornar objetos do tipo `Page<T>`, permitindo paginação e ordenação nativa pelo banco.
- `[x]` **Cache em Memória e Distribuído (Redis):**
  - **O quê:** Armazenar temporariamente em cache os resultados do motor de matching de candidatos/vagas e os consolidados de relatórios ESG/Saúde do Time (dados com alto custo de processamento que mudam com pouca frequência).
  - **Como:** Habilitar `@EnableCaching` no Spring Boot e integrar com um serviço Redis na nuvem.
- `[x]` **Segregação de Conexões (Read/Write Splitting):**
  - **O quê:** Separar as requisições de escrita no banco de dados das consultas pesadas de relatórios e dashboards.
  - **Como:** Configurar múltiplos DataSources no HikariCP, roteando consultas `GET` para réplicas de leitura do MySQL e operações de escrita (`POST`, `PUT`, `DELETE`) para o banco de dados principal (Master).

---

## 3. DevOps, Monitoramento e Observabilidade
Para que a equipe consiga prever falhas e monitorar a saúde da aplicação na nuvem:

- `[x]` **Métricas com Prometheus & Grafana:**
  - **O quê:** Monitorar em tempo real métricas de desempenho do servidor (uso de CPU, consumo de memória heap, tempo médio de resposta das rotas HTTP, conexões ativas no pool de banco).
  - **Como:** Adicionar a dependência do Micrometer Registry Prometheus no `pom.xml`, coletar os dados na rota `/actuator/prometheus` e configurar painéis visuais no Grafana.
- `[x]` **Ingestão de Logs Estruturados:**
  - **O quê:** Padronizar a saída de logs do sistema para facilitar a indexação e busca rápida em caso de bugs na produção.
  - **Como:** Configurar o Logback para gerar logs em formato estruturado (JSON) e direcionar a saída para ferramentas de centralização de logs (ex: Loki, ELK Stack, ou Datadog).
- `[ ]` **Ambiente de Homologação (Staging):**
  - **O quê:** Garantir que novas funcionalidades sejam testadas na nuvem antes de irem a público.
  - **Como:** Configurar no Render/Vercel um segundo conjunto de serviços com pipeline de deploy atrelado à branch `develop`. Como o projeto utiliza um único servidor Raff, separar homologação em um schema MySQL exclusivo e usar dados sintéticos, mantendo a branch `main` como produção estável.

---

## 4. Inteligência e Recursos de Produto
Adicionar valor tecnológico e diferenciais competitivos ao ecossistema do **AppBiT**:

- `[x]` **Motor de Matching Inteligente (Inteligência Artificial & NLP):**
  - **O quê:** Substituir o matching de termos exatos por busca semântica inteligente.
  - **Como:** Motor adaptativo que consome a API da OpenAI/Gemini se chaves de API estiverem ativas, ou faz fallback local usando a distância Jaro-Winkler de similaridade de strings associando termos correlacionados e equivalências tecnológicas (ex: React = ReactJS, Postgres = PostgreSQL). Justificativa de IA exibida nos cards da shortlist.
- `[x]` **Geração Automática de Insights ESG & Mapa Interativo:**
  - **O quê:** Oferecer sugestões proativas aos recrutadores e gestores de ESG com base nos dados consolidados de cobertura de sinal, mentoria técnica e formação educacional regionais, com visualização em mapa dinâmico de Florianópolis.
  - **Como:** O backend gera alertas analíticos sobre barreiras de conectividade e o frontend plota os marcadores correspondentes com Leaflet e OpenStreetMap exibindo popups dinâmicos de dados de rede.
- `[x]` **Relatórios e Auditoria ESG (Exportação):**
  - **O quê:** Permitir a exportação dos dados e gráficos gerados pela plataforma.
  - **Como:** Rota para download de PDFs assinados digitalmente e planilhas formatadas (.xlsx) dos indicadores de diversidade, saúde do time e impacto de capacitações regionais para fins de compliance das empresas.

---

## 5. Próximos Passos Prioritários (Checklist Operacional)

Para o acompanhamento detalhado de execução, prazos e responsáveis, consulte o [CHECKLIST_PROXIMOS_PASSOS.md](file:///c:/Repositorio/S06-26-AB-Equipe_23/docs/CHECKLIST_PROXIMOS_PASSOS.md).

- [ ] **Curto Prazo (1 a 2 semanas):**
  - [x] Mitigar cold start no Render com ping de 14 min no workflow de keep-alive.
  - [ ] Configurar monitoramento de erros em tempo real (Sentry) no frontend e backend.
  - [x] Incluir testes E2E com Playwright na esteira de CI do GitHub Actions.
  - [x] Confirmar o encerramento formal da última execução Playwright em estado `passed` (3 testes aprovados; 30 verificações).
- [ ] **Médio Prazo (2 a 4 semanas):**
  - [x] Implementar o Portal do Candidato com formulário de cadastro e consentimento LGPD.
  - [x] Integrar paginação visual no frontend para grandes volumes de vagas e candidatos.
  - [x] Adicionar ciclo de feedback e justificativa de aprovação/reprovação na shortlist.
  - [ ] Implementar criptografia AES-256 no JPA para dados sensíveis em repouso.
  - [ ] Adicionar rate limiting (Bucket4j) em endpoints de login e match.
- [ ] **Longo Prazo:**
  - [ ] Executar programa de testes piloto com 3 a 5 empresas parceiras.
  - [ ] Integrar notificações transacionais automáticas por e-mail (candidatos e mentores).
  - [ ] Implementar embeddings vetoriais de IA para matching semântico avançado.
