package com.ghosttrace.model;

import java.util.ArrayList;
import java.util.List;

public class Trace {
    private String traceId;
    private List<Span> spans;

    public Trace() {
        this.spans = new ArrayList<>();
    }

    public Trace(String traceId) {
        this.traceId = traceId;
        this.spans = new ArrayList<>();
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public List<Span> getSpans() {
        return spans;
    }

    public void addSpan(Span span) {
        this.spans.add(span);
    }

    @Override
    public String toString() {
        return "Trace{" +
                "traceId='" + traceId + '\'' +
                ", spansCount=" + spans.size() +
                '}';
    }
}