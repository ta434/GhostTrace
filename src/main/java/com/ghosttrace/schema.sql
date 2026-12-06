-- Stores application performance trace data for tracing and memory analysis.
-- id: Auto-generated row number (1, 2, 3, ...) so every record has a unique ID.
-- trace_id: A unique tracking code identifying a single user request as it travels through the system.
-- service_name: The part of the application that handled the request.
-- latency_ms: How many milliseconds the request took, used to identify slow pages.
-- heap_used_mb: How much JVM memory in MB the application was using, used to investigate memory leaks.

CREATE TABLE IF NOT EXISTS trace_metrics (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    trace_id VARCHAR(255) NOT NULL,
    service_name VARCHAR(255) NOT NULL,
    latency_ms BIGINT NOT NULL,
    heap_used_mb NUMERIC(10,2) NOT NULL,
    status VARCHAR(20) DEFAULT 'COMPLETED'
);

ALTER TABLE trace_metrics ADD COLUMN IF NOT EXISTS status VARCHAR(20) DEFAULT 'COMPLETED';
ALTER TABLE trace_metrics ADD COLUMN IF NOT EXISTS heap_used_mb NUMERIC(10,2);
