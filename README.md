# App BiT

App BiT helps companies create fairer, privacy-conscious and data-driven hiring shortlists by combining candidate matching, anonymized screening and business intelligence analysis.

![Java](https://img.shields.io/badge/Java-21-007396?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-Backend-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-Frontend-61DAFB?style=for-the-badge&logo=react&logoColor=black)
![TypeScript](https://img.shields.io/badge/TypeScript-3178C6?style=for-the-badge&logo=typescript&logoColor=white)
![Python](https://img.shields.io/badge/Python-Data_BI-3776AB?style=for-the-badge&logo=python&logoColor=white)
[![Power BI](https://img.shields.io/badge/Power_BI-Dashboards-F2C811?style=for-the-badge&logo=powerbi&logoColor=black)](docs/power-bi-dashboard-tela-2.md)
[![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)](LICENSE)
[![CI](https://img.shields.io/badge/CI-AppBit_Full_MVP-success?style=for-the-badge)](https://github.com/No-Country-simulation/S06-26-AB-Equipe_23/actions/workflows/full-mvp-ci.yml)

## Overview

App BiT is an intelligent recruiting MVP designed to support objective, inclusive and privacy-first hiring decisions.

The platform generates candidate shortlists based on job requirements, calculates match scores, protects sensitive candidate information during the first screening stage and supports decision-making with regional connectivity analysis and BI indicators such as Turnover, ESG and Team Health.

## Deploy Links (Live Demo)

- **Frontend Application (Web):** [https://appbit-frontend.onrender.com](https://appbit-frontend.onrender.com)
- **Backend API Health:** [https://appbit-backend-0v3u.onrender.com/actuator/health](https://appbit-backend-0v3u.onrender.com/actuator/health)

## MVP Results

- 8 official demo candidates validated.
- Candidate shortlist generated with match score.
- Sensitive candidate data protected during first screening.
- Contact information released only after explicit approval.
- BI-ready datasets prepared for Power BI analysis.
- Backend, frontend and Data / BI layer integrated into main.
- Full MVP CI validated with Backend, Frontend and Data / BI jobs.
- MVP version published as v1.0.0-mvp.

## Product Preview

The BI preview below uses the demonstrative company metrics dataset prepared for the MVP. It represents the dashboard structure for Turnover, ESG and Team Health analysis and is not a live embedded Power BI report.

![BI dashboard preview](docs/assets/bi-dashboard-preview.png)

Related BI assets:

- `data/powerbi/shortlist_candidatos_powerbi.csv`
- `data/powerbi/insights_regioes_powerbi.csv`
- `data/powerbi/metricas_empresa_demo.csv`
- `exports/mock_dashboard_metricas_empresa.html`

## Key Features

- Candidate matching based on job requirements and profile attributes.
- Privacy-first screening with anonymized candidate data.
- Sensitive contact release only after explicit approval.
- Bias-aware shortlist flow to reduce exposure of unnecessary personal data.
- Regional connectivity insights to support inclusive hiring decisions.
- BI-ready datasets for Power BI dashboards.
- Turnover, ESG and Team Health indicators for business analysis.
- Validation scripts to keep score, shortlist and BI outputs consistent.
- Candidate accounts with password-protected sign-in and self-service profile updates.

### Candidate portal

Candidate registration now creates both a talent profile and a secure account. Candidates
must provide an email and a password with at least 8 characters, including uppercase,
lowercase and a number. The same email and password can be used on the sign-in page to
view and update the candidate's own profile; candidate accounts cannot access recruiter
screens or recruiter APIs.

Authenticated candidates can request profile anonymization with `DELETE /candidato/me`.
The operation deactivates the account, removes direct profile data and skills, clears
free-text history, and retains non-identifying operational records. The request returns
`204 No Content`; the account cannot be used again.

## Architecture

```mermaid
flowchart LR
    A[Frontend - React and TypeScript] --> B[Backend - Java 21 and Spring Boot]
    B --> C[(Database - MySQL and H2)]
    B --> D[Matching Engine - Score and Privacy Rules]
    D --> E[Data / BI Layer - Python, CSV and Power BI]
    E --> F[Dashboards - Shortlist, ESG, Turnover and Connectivity]
```

Simplified flow:

```text
Frontend -> Backend API -> Matching and Privacy Rules -> Data / BI Outputs -> Dashboards
```

## Tech Stack

### Backend

- Java 21
- Spring Boot
- Maven
- Flyway
- H2
- MySQL
- JWT

### Frontend

- React
- TypeScript
- Vite
- Axios

### Data / BI

- Python
- Power BI
- DAX
- CSV
- Pytest

## Project Structure

```text
backend/      Backend API, business rules, authentication and migrations
frontend/     Web interface and backend integration
data/         Processed datasets for BI and dashboards
docs/         Technical and analytical documentation
scripts/      Data generation, validation and integration scripts
tests/        Score, anonymization and regression tests
```

## How to Run

### Prerequisites

| Tool | Version | Purpose |
|---|---|---|
| Java | 21 | Backend |
| Maven Wrapper | included | Build backend |
| MySQL | 8+ | Database |
| Node.js | 18+ | Frontend |
| npm | 9+ | Frontend dependencies |
| Python | 3.10+ | Data / BI validation |

---

### Step 1 — Create the database

Open MySQL Workbench or a MySQL terminal and run:

```sql
CREATE DATABASE IF NOT EXISTS appbit
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

---

### Step 2 — Configure backend environment

Copy the example file and fill in your MySQL credentials:

```bash
cp backend/env.example backend/.env
```

Edit `backend/.env`:

```env
DB_HOST_APPBIT=localhost
DB_PORT_APPBIT=3306
DB_NAME_APPBIT=appbit
DB_USER_APPBIT=root
DB_PASSWORD_APPBIT=your_mysql_password
ENCRYPTION_KEY=replace_with_a_generated_random_key
JWT_SECRET=97c4e511488e02bf17dbec1451d0879e64e526487e411ea3ad858db4d94cd2f3
JWT_EXPIRATION_MS=86400000
APP_CORS_ALLOWED_ORIGINS=http://localhost:5173,http://localhost:4173
```

> Note: Spring Boot reads these as system environment variables, not directly from `.env`.
> On Windows, set them in the current terminal session before running:
>
> ```powershell
> $env:DB_PASSWORD_APPBIT="your_mysql_password"
> $rng = [Security.Cryptography.RandomNumberGenerator]::Create()
> $keyBytes = New-Object byte[] 48
> $rng.GetBytes($keyBytes)
> $env:ENCRYPTION_KEY = [Convert]::ToBase64String($keyBytes)
> $rng.Dispose()
> ```
>
> Or configure them in your IDE run configuration.
> Replace the sample value with a generated key. `ENCRYPTION_KEY` is required and must be kept stable: changing it makes existing encrypted candidate data unreadable.

---

### Step 3 — Run the backend

Open a terminal in the `backend/` folder:

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
.\mvnw.cmd spring-boot:run
```

On first run, Flyway applies all migrations automatically (V1 to V9).
This creates all tables and seeds the demo data — candidates, regions, training tracks, events, mentors, jobs and authentication.

Expected output when ready:

```
Successfully validated 9 migrations to schema "appbit"
Tomcat started on port 8080
Started AppbitApplication in X seconds
```

The API is now available at `http://localhost:8080`.

Demo credentials:

```
email:  recrutador@appbit.com.br
senha:  Recrutador@Bit2026!
```

---

### Step 4 — Run the frontend

Open a **second terminal** at the project root (where `package.json` is):

```bash
npm install   # only needed on first run
npm run dev
```

The frontend starts at `http://localhost:5173` and connects to the backend at `http://localhost:8080`.

---

### Step 5 — Validate the data layer (optional)

```bash
python scripts/valida_integracao_bi.py
```

Expected output:

```
OK: candidatos=8, privacidade preservada
OK: antenas=132, regioes=24, sessoes e concentracao reconciliadas
OK: metricas empresariais demonstrativas=1152, segmentos=8
OK: servicos_mvp formacoes=6, eventos=24, mentorias=10
OK: locais de eventos mapeados para 24 regioes validas
OK: artefatos artificiais de candidatos ausentes
```

---

### Quick reference — two terminals

| Terminal | Folder | Command |
|---|---|---|
| 1 — Backend | `backend/` | `.\mvnw.cmd spring-boot:run` |
| 2 — Frontend | project root | `npm run dev` |

---

### Run backend tests

```bash
# All tests (52)
.\mvnw.cmd test

# Matching logic only
.\mvnw.cmd test -Dtest=MatchingServiceTest

# Migration counts
.\mvnw.cmd test -Dtest=MigrationV5CountsTest
```

## Environment Variables

```env
DB_HOST_APPBIT=localhost
DB_PORT_APPBIT=3306
DB_NAME_APPBIT=appbit
DB_USER_APPBIT=root
DB_PASSWORD_APPBIT=your_password
JWT_SECRET=your_secure_secret_key
JWT_EXPIRATION_MS=86400000
VITE_API_URL=http://localhost:8080
```

## Documentation

Additional project documentation is available in the `docs/` directory, including:

- [Checklist Operacional — Próximos Passos (Pós-MVP)](docs/CHECKLIST_PROXIMOS_PASSOS.md) — Tarefas práticas, prioridades e critérios de aceite pós-MVP.
- [Roadmap de Evolução Técnica](docs/ROADMAP_EVOLUCAO_MVP.md) — Evolução arquitetural, infraestrutura e produto.
- [Relatório de Evolução e Qualidade](docs/RELATORIO_EVOLUCAO_E_QUALIDADE.md) — Métricas de teste, diagnóstico de cold start e qualidade.
- [Relatório de atividades — 28/12/2026](docs/relatorio-atividades-2026-12-28.md) — Banco Raff, melhorias visuais, segurança e validações do dia.
- [Contrato da API](docs/contrato-api.md) — Especificação dos endpoints e payloads REST.
- [Cálculo do Score de Match](docs/score-match.md) — Regras de pontuação, pesos e anonimização de candidatos.
- [Dashboards e Medidas DAX do Power BI](docs/power-bi-medidas-dax.md) — Documentação da camada analítica e BI.


## Team Project and Contributions

App BiT was developed as a team project during the No Country simulation program.

| Contributor | Focus | Contribution |
| --- | --- | --- |
| Pedro Paullo Azevedo | Data / BI and integration support | Structured BI-ready datasets, validated the 8-candidate shortlist, supported score_match validation, documented data storytelling, prepared dashboard assets and checked anonymization rules. |
| Alessandra Heiser | Project management | Organized delivery priorities, aligned requirements with the team and supported sprint coordination for the MVP presentation. |
| Andre Ribeiro | Data analysis | Audited the score_match logic, validated error scenarios, supported regression tests and documented how the matching algorithm behaves. |
| Julio Noronha | Backend development | Built and stabilized backend services, authentication, database integration, migrations and backend CI validation. |

See [AUTHORS.md](AUTHORS.md) for contributor details.

## Status

MVP - deployed and live in production.

| Environment | Status | URL |
|---|---|---|
| Frontend | Live | https://appbit-frontend.onrender.com |
| Backend API | Live | https://appbit-backend-0v3u.onrender.com |
| Database | Live | Aiven MySQL 8.4 |

## Contributing

For a detailed guide on how to clone, run, change and deploy the project, see:

[docs/CONTRIBUINDO.md](docs/CONTRIBUINDO.md)

Quick summary:
1. Clone the repository and create the local `appbit` database
2. Configure `backend/.env` with your MySQL credentials
3. Run the backend: `.\mvnw.cmd spring-boot:run`
4. Run the frontend: `npm run dev`
5. Create a feature branch, make your changes and open a Pull Request to `main`

Merging to `main` triggers automatic deploy on Render.

## Authors and Contributors

This project was developed by the App BiT team during the No Country simulation program.

See [AUTHORS.md](AUTHORS.md) for contributor details.

## License

This project is licensed under the MIT License.

See [LICENSE](LICENSE) for details.
