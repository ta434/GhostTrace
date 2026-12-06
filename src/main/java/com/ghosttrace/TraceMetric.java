package com.ghosttrace;

public class TraceMetric {
    private long id;
    private String traceId;
    private String serviceName;
    private long latencyMs;
    private double heapUsedMb;
    private String status = "COMPLETED";

    public TraceMetric() {
    }

    public TraceMetric(String traceId, String serviceName, long latencyMs, double heapUsedMb) {
        this.traceId = traceId;
        this.serviceName = serviceName;
        this.latencyMs = latencyMs;
        this.heapUsedMb = heapUsedMb;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getTraceId() { return traceId; }
    public void setTraceId(String traceId) { this.traceId = traceId; }
    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }
    public long getLatencyMs() { return latencyMs; }
    public void setLatencyMs(long latencyMs) { this.latencyMs = latencyMs; }
    public double getHeapUsedMb() { return heapUsedMb; }
    public void setHeapUsedMb(double heapUsedMb) { this.heapUsedMb = heapUsedMb; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
