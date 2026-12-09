# AGENT.md — GhostTrace APM

## 1. Project Overview & End-to-End Architecture
GhostTrace is an end-to-end Application Performance Monitoring (APM) backend and live dashboard built with Java and PostgreSQL. It captures, ingests, stores, analyzes, and visualizes service latency and JVM heap telemetry.

**Full Data Pipeline:**
1. **Capture (Collector / Client):** Measures request execution duration (`System.nanoTime()`) and JVM heap memory (`ManagementFactory.getMemoryMXBean()`), shipping JSON payloads to GhostTrace.
2. **Ingest (REST API & Queue):** `POST /api/metrics` validates payloads and pushes them into a thread-safe, bounded `BlockingQueue` (`202 Accepted`) without blocking HTTP threads on database I/O.
3. **Process & Persist (Worker & DAO Layer):** A background `ExecutorService` drains metrics in batches and writes them to PostgreSQL using HikariCP connection pooling, JDBC batching, and ACID transactions.
4. **Analyze & Alert (Alert Engine):** Evaluates latency thresholds (`p95`/`p99` and slow-trace spikes) and JVM heap pressure, managing `OPEN` and `RESOLVED` incidents in the `alerts` table.
5. **Visualize & Deploy (Dashboard & Docker):** Serves time-series telemetry and active alerts via REST endpoints to a web dashboard (live latency and heap charts), packaged for one-command startup via `Dockerfile` and `docker-compose.yml`.

---

## 2. Tech Stack & Strict Boundaries
- **Language & Build:** Java 17+ with Apache Maven (`pom.xml`)
- **Database:** PostgreSQL (Docker container: `ghosttrace-pg`, DB: `ghosttrace`, user: `ghost_admin`) — chosen for `JSONB` metadata support, native percentiles (`PERCENTILE_CONT`), time-bucketing (`DATE_TRUNC`), and concurrent read/write throughput.
- **Database Access:** Pure JDBC (`java.sql.*`) + **HikariCP** for connection pooling.
- **Testing:** JUnit 5 (`mvn test`)
- **Frontend:** Lightweight HTML/CSS/JavaScript dashboard with live charts (no heavy SPA build toolchain required).
- **Strict Constraints:**
  - Do **not** introduce Spring Boot, Hibernate, JPA, or any ORM framework.
  - Keep dependencies minimal, explicit, and lightweight.

---

## 3. Build, Test, Run & Docker Commands
- **Compile project:**
  `mvn compile`
- **Run automated JUnit test suite:**
  `mvn test`
- **Run manual DAO verification check:**
  `mvn compile exec:java "-Dexec.mainClass=com.ghosttrace.DaoVerificationCheck"`
- **Open PostgreSQL CLI shell:**
  `docker exec -it ghosttrace-pg psql -U ghost_admin -d ghosttrace`
- **Start full stack (app + database):**
  `docker-compose up --build`

---

## 4. Database & JDBC Standards (9-Table Schema)
GhostTrace persists telemetry across 9 normalized PostgreSQL tables (including `trace_metrics`, services, endpoints, spans, rollups, and `alerts`). All database code must follow these rules:

- **DAO Isolation:** All SQL strings and `java.sql.*` imports belong strictly inside `*DAO` classes (e.g., `TraceMetricDAO`, `AlertDAO`). HTTP handlers, queue workers, and business logic must never contain raw SQL.
- **Connection Pooling:** Acquire connections from a shared `HikariDataSource` pool—never open raw `DriverManager.getConnection(...)` calls inside request or worker loops.
- **SQL Injection Defense:** Always use `PreparedStatement` with `?` parameter placeholders. Never concatenate variables into SQL strings.
- **Resource Management:** Always wrap `Connection`, `PreparedStatement`, and `ResultSet` in `try-with-resources` blocks.
- **Explicit Columns & Bounded Reads:** Never use `SELECT *`. Always specify column names and include `LIMIT ?` on `SELECT` queries.
- **Batching & Transactions:** High-throughput batch writes must use `addBatch()` / `executeBatch()` inside explicit ACID transactions (`conn.setAutoCommit(false)`, `conn.commit()`, and `conn.rollback()` on failure).
- **Exception Propagation:** DAOs must declare `throws SQLException` so callers (workers, alert evaluators, REST handlers) can retry, roll back, or return proper HTTP error codes.

---

## 5. Domain, Concurrency & API Rules
- **Telemetry Lifecycle (`trace_metrics`):**
  - Completed metric rows are immutable and append-only.
  - Long-running operations insert with `status = 'IN_PROGRESS'` and finalize via `TraceMetricDAO.completeTrace(id, latencyMs, heapUsedMb)`, updating both `latency_ms` and `heap_used_mb` and setting `status = 'COMPLETED'`.
- **Non-Blocking Ingestion:** Ingestion endpoints must never perform synchronous database writes; enqueue incoming events into `BlockingQueue` and handle queue-full backpressure gracefully (`429 Too Many Requests` or `503 Service Unavailable`).
- **Graceful Shutdown:** Register shutdown hooks to stop accepting new traffic, drain remaining items from `BlockingQueue`, shut down `ExecutorService` threads cleanly, and close `HikariDataSource`.
- **Alert Lifecycle (`alerts`):** Alerts transition from `OPEN` to `RESOLVED` once metrics return below configured thresholds; avoid firing duplicate open alerts for the same ongoing incident.
- **REST API Conventions:** Return consistent JSON responses with standard HTTP status codes (`200`, `201`, `202`, `400`, `404`, `500`) and centralized exception handling.

---

## 6. Configuration, Security & Git Workflow
- **Externalized Secrets:** Load database URLs, credentials, pool sizes, and alert thresholds from environment variables (with local dev defaults), never committing `.env` files or production secrets.
- **Branching Strategy:** Never commit directly to `main`. Branch off `main` using `feat/<topic>`, `fix/<topic>`, `test/<topic>`, `refactor/<topic>`, or `docs/<topic>`.
- **Commit Messages:** Follow Conventional Commits (`feat:`, `fix:`, `test:`, `refactor:`, `docs:`, `chore:`).