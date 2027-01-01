# ClearPact — Compliance-First Contract & Policy Auditor

**ClearPact** is a full-stack contract risk auditing application built with **Java 25 (LTS)**, **Spring Boot 4.2.1**, **Spring AI 2.1.1**, **Apache PDFBox 3.0.8**, and **React 19.3.1 + Vite + TypeScript + Tailwind CSS**.

Designed for small businesses and non-lawyer decision-makers, ClearPact audits vendor agreements, SaaS MSAs, NDAs, and commercial leases in parallel to flag hidden traps—such as evergreen auto-renewals, unlimited liability, and unilateral price hikes—and generates balanced redline rewrites in a split-screen review workspace.

---

## Architecture Overview

```mermaid
flowchart LR
    UI["React 19.3.1 + Vite SPA\n(Split-Screen Redline Workspace)"] -->|REST / Multipart PDF| CTRL["ContractAuditController\n(Spring Boot 4.2.1)"]
    CTRL --> PDF["PdfTextExtractionService\n(Apache PDFBox 3.0.8)"]
    PDF --> CHUNK["ContractChunkingService\n(Clause & Page Segmentation)"]
    CHUNK --> AUDIT["ClauseAuditorService\n(Java 25 Virtual Threads + Semaphore)"]
    PLAY["PolicyPlaybookService\n(10 Compliance Rules)"] --> AUDIT
    AUDIT --> AI["Spring AI 2.1.1 ChatClient\n(Strict Structured JSON Output)"]
    AI -->|Default Local Free| OLLAMA["Ollama (qwen2.5:7b)"]
    AI -->|Optional Free Cloud| OPENAI["OpenAI-Compatible API\n(Groq / Gemini / OpenAI)"]
```

### Key Engineering Highlights
- **Java 25 (LTS) — Zero Preview Flags:** Uses finalized `Executors.newVirtualThreadPerTaskExecutor()`, `Semaphore`, `CompletableFuture.orTimeout(...)`, Java `record` DTOs, `switch` expressions, and text blocks (no `--enable-preview`).
- **Compliance-First Deterministic Layer:** Combines LLM clause evaluation with deterministic score clamping, risk-level normalization, mandatory protection gap checks (`Liability Cap`, `Termination`, `Data Privacy & Security`), and graceful per-clause fallback on provider timeout.
- **Zero-Cost Local & Cloud Flexibility:** Defaults to local **Ollama** (zero cost, unlimited, private) and switches to free-tier OpenAI-compatible APIs (Groq, Gemini OpenAI-compat, or OpenAI) via environment variables—zero hardcoded secrets.
- **Interactive Split-Screen Review UI:** Upload PDFs, paste text, or run 1-click sample audits; filter clauses by severity; inspect original vs. suggested redlines; accept/dismiss changes; and export a clean redline audit report.

---

## Project Structure

```text
clearpact/
├── .gitignore
├── .env.example
├── README.md
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/clearpact/
│       │   │   ├── ClearPactApplication.java
│       │   │   ├── config/          (AiClientConfig, ClearPactProperties, WebCorsConfig)
│       │   │   ├── controller/      (ContractAuditController)
│       │   │   ├── dto/             (AuditRequestText, AuditResponse, SampleContractDto, ApiErrorResponse)
│       │   │   ├── exception/       (GlobalExceptionHandler + domain exceptions)
│       │   │   ├── model/           (RiskLevel, PolicyRule, ContractClause, ExtractedDocument, ClauseAuditFinding, AuditSummary)
│       │   │   └── service/         (PdfTextExtractionService, ContractChunkingService, PolicyPlaybookService, SampleContractService, ClauseAuditorService)
│       │   └── resources/application.yml
│       └── test/java/com/clearpact/service/
│           ├── ClauseAuditorServiceTest.java
│           ├── ContractChunkingServiceTest.java
│           └── PdfTextExtractionServiceTest.java
└── frontend/
    ├── package.json
    ├── vite.config.ts
    ├── tsconfig.json
    ├── index.html
    └── src/
        ├── App.tsx
        ├── main.tsx
        ├── index.css
        ├── vite-env.d.ts
        ├── api/auditApi.ts
        ├── types/audit.ts
        └── components/
            ├── UploadPanel.tsx
            ├── RiskSummaryBar.tsx
            ├── ContractViewerPane.tsx
            ├── RedlineReviewPane.tsx
            └── PlaybookModal.tsx
```

---

## Quick Start

### 1. Start the LLM Provider (Default: Local Ollama)
```powershell
ollama pull qwen2.5:7b
```

### 2. Run the Backend (`clearpact-backend`)
```powershell
cd clearpact\backend
mvn test
mvn spring-boot:run
```
Backend runs at `http://localhost:8080`.

#### Optional: Switch to a Free-Tier OpenAI-Compatible Provider (e.g., Groq)
```powershell
$env:CLEARPACT_AI_PROVIDER="openai"
$env:OPENAI_BASE_URL="https://api.groq.com/openai"
$env:OPENAI_API_KEY="your-api-key-here"
$env:OPENAI_CHAT_MODEL="openai/gpt-oss-20b"
$env:CLEARPACT_MAX_CONCURRENCY="2"
mvn spring-boot:run
```

### 3. Run the Frontend (`clearpact-ui`)
```powershell
cd clearpact\frontend
npm install
npm run dev
```
Open `http://localhost:5173` in your browser and click one of the **1-Click Sample Contracts** or upload a `.pdf`.

---

## REST API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/actuator/health` | Service health check |
| `GET` | `/api/v1/audits/playbook` | Returns all 10 compliance playbook rules |
| `GET` | `/api/v1/audits/samples` | Lists built-in sample contracts |
| `POST` | `/api/v1/audits/samples/{sampleId}` | Audits a built-in sample (`vendor-saas-msa` or `commercial-office-lease`) |
| `POST` | `/api/v1/audits/text` | Audits pasted contract text (`contractName`, `contractText`) |
| `POST` | `/api/v1/audits/pdf` | Audits an uploaded PDF (`multipart/form-data`, part `file`, max 10 MB) |
