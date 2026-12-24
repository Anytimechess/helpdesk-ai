# HelpDesk AI — Project Blueprint & AI Context Handoff Doc

> **How to use this document in a fresh chat:**  
> Copy-paste or attach this file at the start of any new chat with an AI model, update the **Progress Tracker** at the bottom, and say:  
> *"Read this project blueprint. Follow the AI Collaboration Rules strictly. I am currently working on [Feature X, Step Y]. Help me plan/review/build only the next small slice."*

---

## 1. Developer Profile & Learning Goals
- **Current Skill Level:** Beginner in AI; already knows **Java, Spring Boot, JPA, and SQL**.
- **Primary Goals:**
  1. Learn how to effectively direct AI coding agents and build real projects feature-by-feature.
  2. Understand software architecture deeply (not just "vibe coding" without comprehension).
  3. Build a production-style portfolio project combining **strong backend engineering + practical AI engineering** for 2027 job readiness.

---

## 2. AI Collaboration Rules (Instructions for Any Model Reading This)
When helping the developer on this project, **strictly follow these rules**:
1. **Incremental Only:** Never generate the entire project or multiple features at once. Work strictly on the current feature and one small vertical slice at a time (e.g., migration + entity → repository → service → controller → test).
2. **Plan Before Coding:** Always propose a short step-by-step plan and wait for confirmation before writing or editing files.
3. **Architecture & "Why" First:** Explain *why* a pattern, annotation, index, or boundary is chosen and mention key tradeoffs (e.g., why DTOs instead of returning Entities, why `@Transactional` is placed at the service layer).
4. **Non-Negotiable Engineering Standards:**
   - Use **Flyway** SQL migrations for all schema changes (never `spring.jpa.hibernate.ddl-auto=update`).
   - Never return JPA `@Entity` classes directly from controllers; always use explicit request/response DTOs.
   - Enforce Bean Validation (`@Valid`) and centralized exception handling (`@RestControllerAdvice`).
   - Avoid N+1 queries and `LazyInitializationException`; keep database queries explicit and indexed.
   - Write real tests (JUnit 5 + Mockito + **Testcontainers** for PostgreSQL integration tests).
5. **Tutor Checkpoints:** At the end of a feature, ask the developer 2–3 short architectural check questions (e.g., *"What happens if two agents claim the same ticket simultaneously?"*) to reinforce understanding.

---

## 3. Product Overview: What HelpDesk AI Solves

### The Real-World Problem
Companies receive hundreds of daily support requests (*"Charged twice"*, *"Password reset broken"*, *"App crashes on checkout"*). Without a structured system:
- Requests get lost, or two agents accidentally reply to the same ticket.
- Agents waste hours manually reading, categorizing, and prioritizing incoming tickets.
- Customers wait hours for answers that already exist in the company's help documentation.

### What HelpDesk AI Does
**HelpDesk AI** is the **backend brain of a smart customer support platform** serving two main roles:
1. **Customers (`CUSTOMER`):**
   - Register/log in, submit support tickets, track status (`OPEN` → `IN_PROGRESS` → `RESOLVED` → `CLOSED`), and post comments.
   - *(Later phase)* Use an AI chat assistant that answers FAQ questions from official help docs and can safely look up or create **only that logged-in customer's** tickets.
2. **Support Agents (`AGENT` / `ADMIN`):**
   - View a sorted queue of tickets with filters and pagination.
   - Safely **claim** a ticket without race conditions (two agents cannot claim the same ticket).
   - *(Later phase)* Receive automatic AI triage (`category`, `priority`, `oneLineSummary`) on new tickets, and generate **1-click AI draft replies** grounded with citations from official knowledge-base articles.

---

## 4. Target Tech Stack

| Layer | Choice | Purpose |
| :--- | :--- | :--- |
| Language & Framework | **Java 21 + Spring Boot 4.x** | Core REST API backend |
| Persistence | **Spring Data JPA + PostgreSQL** | Relational data & transactions |
| Schema Migrations | **Flyway** | Versioned SQL DDL scripts |
| Vector Search (Phase 5+) | **PostgreSQL (`pgvector`)** | Store & search help-doc embeddings in SQL |
| Security | **Spring Security + JWT** | Stateless auth & role-based access |
| Testing | **JUnit 5 + Mockito + Testcontainers** | Unit + real PostgreSQL integration tests |
| AI Integration (Phase 4+) | **Spring AI (or Gemini/OpenAI REST SDK)** | Structured JSON outputs, RAG, tool calling |
| Packaging | **Docker + Docker Compose** | Reproducible app + Postgres (`pgvector`) setup |

---

## 5. Architecture & Package Layout

Start as a clean **Modular Monolith** (organized by domain/feature under `com.helpdeskai.*`):

```text
src/main/java/com/helpdeskai/
├── common/              # Global exception handler, pagination DTOs, base config
├── auth/                # Register, login, JWT filter, SecurityFilterChain, User entity
├── ticket/              # Ticket, TicketComment, TicketHistory, CRUD, claim locking
├── triage/              # (Feature 4) Async AI classification + fallback handling
├── knowledgebase/       # (Feature 5) KB articles, chunking, pgvector embeddings, draft reply
└── assistant/           # (Feature 6) Customer chat endpoint + safe AI @Tool definitions
```

### Key Architectural Boundaries
- **Controllers:** HTTP only (parse/validate request DTOs, extract authenticated user, map response DTOs, return HTTP status codes). Zero business logic or SQL.
- **Services:** Business rules, authorization checks, `@Transactional` boundaries, optimistic locking handling.
- **Repositories:** Data access only (Spring Data JPA / native SQL / pgvector queries).
- **AI Modules (`triage`, `knowledgebase`, `assistant`):** Isolated behind service interfaces with timeouts, fallbacks, and strict permission checks so an AI failure never breaks core ticket persistence.

---

## 6. Core Data Model Evolution

### Phase 1–3 Tables (Pure SQL / Relational Core)
1. **`users`**
   - `id` (BIGSERIAL PK), `email` (UNIQUE), `password_hash`, `full_name`, `role` (`CUSTOMER`, `AGENT`, `ADMIN`), `created_at`
2. **`tickets`**
   - `id` (PK), `title`, `description`, `status` (`OPEN`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`), `priority` (`LOW`, `MEDIUM`, `HIGH`, `URGENT`), `category` (`GENERAL`, `BILLING`, `BUG`, `ACCOUNT`)
   - `created_by` (FK → `users.id`), `assigned_to` (FK → `users.id`, nullable)
   - `ai_summary` (nullable, added in Feature 4), `ai_triage_status` (`PENDING`, `COMPLETED`, `FAILED`)
   - `version` (BIGINT for JPA `@Version` optimistic locking)
   - `created_at`, `updated_at`
3. **`ticket_comments`**
   - `id` (PK), `ticket_id` (FK → `tickets.id`), `author_id` (FK → `users.id`), `body`, `is_internal` (BOOLEAN — internal agent notes hidden from customers), `created_at`
4. **`ticket_history`** (Immutable audit log, Feature 3)
   - `id` (PK), `ticket_id` (FK → `tickets.id`), `changed_by` (FK → `users.id`), `field_name`, `old_value`, `new_value`, `changed_at`

### Phase 5 Tables (RAG / Knowledge Base)
5. **`kb_articles`**
   - `id` (PK), `title`, `category`, `content`, `published` (BOOLEAN), `created_at`, `updated_at`
6. **`kb_chunks`**
   - `id` (PK), `article_id` (FK → `kb_articles.id`), `chunk_index`, `chunk_text`, `embedding` (`vector(768)` or model dimension via `pgvector`)

---

## 7. Feature-by-Feature Implementation Roadmap

### Feature 1: Core Ticketing & Clean SQL Schema
- **Goal:** Basic working REST API backed by PostgreSQL & Flyway (no auth yet until Feature 2).
- **Endpoints:**
  - `POST /api/tickets` — Create ticket
  - `GET /api/tickets` — List tickets with pagination (`page`, `size`, `sort`) & optional filters (`status`, `priority`)
  - `GET /api/tickets/{id}` — Get ticket details + comments
  - `POST /api/tickets/{id}/comments` — Add comment to ticket
  - `PATCH /api/tickets/{id}/status` — Update status
- **Engineering Focus:** Flyway `V1__init_schema.sql`, Request/Response DTOs, `@Valid`, `@RestControllerAdvice` returning consistent error JSON, SQL indexes on `status`, `priority`, `created_by`.
- **Concepts Learned:** Layered flow, DTO vs Entity, SQL migrations, pagination, N+1 awareness (`spring.jpa.show-sql=true`).

---

### Feature 2: Authentication & Role-Based Authorization
- **Goal:** Secure the API with stateless JWT authentication and enforce ownership boundaries.
- **Endpoints:**
  - `POST /api/auth/register` (creates `CUSTOMER` account, hashes password with BCrypt)
  - `POST /api/auth/login` (returns JWT access token)
- **Authorization Rules:**
  - `CUSTOMER` can only create tickets, view *their own* tickets, and comment on *their own* tickets (and cannot see `is_internal = true` comments).
  - `AGENT` / `ADMIN` can view all tickets, filter queue, change status, and add internal notes.
- **Engineering Focus:** `SecurityFilterChain`, `OncePerRequestFilter` for JWT validation, `@AuthenticationPrincipal` / custom user principal, testing `401 Unauthorized` and `403 Forbidden`.
- **Concepts Learned:** Filter chain before DispatcherServlet, authentication vs authorization, preventing IDOR (Insecure Direct Object Reference).

---

### Feature 3: Concurrency Control, Audit Trail & Testcontainers
- **Goal:** Handle real multi-agent concurrency and prove system correctness with real-DB tests.
- **Features:**
  - `POST /api/tickets/{id}/claim` — Assigns ticket to the logged-in `AGENT` and moves status to `IN_PROGRESS`. Uses `@Version` optimistic locking so concurrent claims return `409 Conflict` instead of overwriting silently.
  - **Audit Logging:** Every status change or assignment inserts into `ticket_history` inside the same `@Transactional` method.
  - **Integration Tests:** Spin up real PostgreSQL using **Testcontainers** and test full HTTP flows (`MockMvc` or `TestRestTemplate`), including concurrent claim failure and unauthorized access.
- **Concepts Learned:** ACID transactions, optimistic locking (`@Version`), audit trails, integration testing without H2 mismatch bugs.

---

### Feature 4: AI Auto-Triage with Structured Outputs & Resilience
- **Goal:** Automatically classify and summarize new tickets using an LLM without slowing down or breaking ticket creation.
- **Behavior:**
  - On `POST /api/tickets`, save the ticket immediately (`ai_triage_status = PENDING`) and trigger async triage (`@Async` or event listener after transaction commit via `@TransactionalEventListener`).
  - Prompt LLM to return **strict JSON schema**:
    - `category` (`BILLING`, `BUG`, `ACCOUNT`, `GENERAL`)
    - `priority` (`LOW`, `MEDIUM`, `HIGH`, `URGENT`)
    - `oneLineSummary` (max 150 chars)
  - Validate the JSON output; update the ticket (`ai_triage_status = COMPLETED`), or mark `FAILED` if timeout/invalid JSON occurs—**ticket creation never fails if AI is down**.
- **Concepts Learned:** Calling LLM APIs from Java, structured JSON outputs, `@TransactionalEventListener`, timeouts/retries/fallbacks.

---

### Feature 5: Knowledge Base RAG with PostgreSQL (`pgvector`)
- **Goal:** Let agents generate accurate draft replies grounded in company help docs.
- **Features:**
  - `POST /api/kb/articles` (`AGENT`/`ADMIN`) — Store article, split into chunks, generate embeddings, save into `kb_chunks` (`pgvector` column).
  - `POST /api/tickets/{id}/draft-reply` (`AGENT`) — Embeds the ticket title + description, runs cosine similarity search in PostgreSQL to retrieve top 3 chunks, and prompts LLM: *"Draft a polite reply using ONLY the provided context. Cite article titles. If context is insufficient, say what information is missing."*
- **Concepts Learned:** Embeddings, chunking, `pgvector` similarity queries in PostgreSQL, grounding & citation prompts to prevent hallucinations.

---

### Feature 6: Customer Support AI Agent (Tool Calling) + Docker + Eval
- **Goal:** Add an intelligent chat endpoint that can answer docs questions *and* perform safe backend actions.
- **Endpoint:**
  - `POST /api/assistant/chat` (Authenticated `CUSTOMER`)
- **Tools Exposed to the Agent:**
  1. `searchHelpDocs(query)` → queries `kb_chunks` via RAG.
  2. `getMyTicketStatus(ticketId)` → verifies `ticket.createdBy == currentUserId` inside Java code (never trust the LLM to enforce permissions!).
  3. `createSupportTicket(title, description)` → creates a ticket for `currentUserId` if the docs don't solve their issue.
- **Production Polish:**
  - Write 5–10 simple **evaluation test cases** (checking that triage returns valid categories, RAG cites real articles, and the assistant refuses to access another user's ticket).
  - Add `Dockerfile` + `docker-compose.yml` (`app` + `pgvector/pgvector:pg16`) and a portfolio-ready `README.md` with architecture diagram.
- **Concepts Learned:** ReAct/tool-calling agent loops, authorization inside AI tools, eval testing, containerization.

---

## 8. Progress Tracker (Update Before Switching Chats)

- [x] **Setup:** Spring Boot 4.2.1 (Java 21) + PostgreSQL Docker (`pgvector/pgvector:pg16`) + Flyway initialized
- [ ] **Feature 1:** Core Ticketing CRUD, Pagination, DTOs, Validation, `@RestControllerAdvice` *(Slices 1–2 done: `V1`–`V2`, `common/`, `auth/User*`, `POST /api/tickets`, `GET /api/tickets`)*
- [ ] **Feature 2:** JWT Auth + `CUSTOMER` / `AGENT` role-based access rules
- [ ] **Feature 3:** Optimistic Locking (`@Version`), `ticket_history` audit log, Testcontainers suite
- [ ] **Feature 4:** Async AI Auto-Triage (Structured JSON + timeout/fallback)
- [ ] **Feature 5:** Knowledge Base RAG (`pgvector` chunking + embeddings + cited draft replies)
- [ ] **Feature 6:** Customer AI Assistant (Tool calling + security checks + evals + Docker Compose)

**Current Notes / Blockers:**  
Completed Feature 1 Slice 2 (`POST /api/tickets`, paginated/filtered `GET /api/tickets`, `GlobalExceptionHandler`, `V2__seed_dev_users.sql`), all 6 tests passing against Testcontainers PostgreSQL. Next: Feature 1 Slice 3 (`GET /api/tickets/{id}`, `POST /api/tickets/{id}/comments`, `PATCH /api/tickets/{id}/status`).
