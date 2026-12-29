# HelpDesk AI — Agent & Architecture Rules

Read `PROJECT_BLUEPRINT.md` before proposing or making changes.

## Collaboration Rules
1. **Plan Before Coding:** Propose a short step-by-step plan and wait for confirmation before editing files.
2. **One Small Slice at a Time:** Implement one vertical slice per step (schema -> entity/repo -> service -> controller -> test). Never generate multiple features at once.
3. **Explain the "Why":** Briefly explain architectural choices, SQL impact, and tradeoffs for every change.

## Non-Negotiable Technical Standards
- **Java 21 + Spring Boot 4.x** using **Feature-First + Layer Sub-packages** under `com.helpdeskai.*` (e.g., `ticket.controller`, `ticket.service`, `ticket.repository`, `ticket.entity`, `ticket.dto.{request,response}`, and `common.{dto,exception,util,config}`).
- **Flyway owns the schema:** Never enable `spring.jpa.hibernate.ddl-auto=update`. All DDL changes go in `src/main/resources/db/migration/V{N}__description.sql`.
- **DTO Boundaries:** Never return or accept JPA `@Entity` classes directly in `@RestController` endpoints.
- **Validation & Errors:** Use Jakarta Bean Validation (`@Valid`) on request DTOs and centralize error mapping in `@RestControllerAdvice`.
- **Query Discipline:** Keep `spring.jpa.open-in-view=false`, watch for N+1 queries, and verify with tests.
- **Testing:** Verify changes with JUnit 5 + Testcontainers (`TestcontainersConfiguration`) against real PostgreSQL.
