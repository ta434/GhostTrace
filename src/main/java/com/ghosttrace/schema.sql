-- Stores application performance trace data for tracing and memory analysis.
-- id: Auto-generated row number (1, 2, 3, ...) so every record has a unique ID.
-- trace_id: A unique tracking code identifying a single user request as it travels through the system.
-- service_name: The part of the application that handled the request.
-- latency_ms: How many milliseconds the request took, used to identify slow pages.
-- heap_used: How much JVM memory in MB the application was using, used to investigate memory leaks.

Create Table if not exists trace_metrics(
    id bigint primary key auto_increment,
    trace_id varchar(255) not null,
    service_name varchar(255) not null,
    latency_ms bigint not null,
    heap_used double precision(10,2) not null,
)
