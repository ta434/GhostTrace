package com.ghosttrace;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TraceMetricDAO {
    private static final String INSERT_SQL =
            "INSERT INTO trace_metrics (trace_id, service_name, latency_ms, heap_used_mb, status) VALUES (?, ?, ?, ?, ?)";
    private static final String COMPLETE_TRACE_SQL =
            "UPDATE trace_metrics SET latency_ms = ?, heap_used_mb = ?, status = 'COMPLETED' WHERE id = ?";
    private static final String SELECT_RECENT_BY_SERVICE_SQL =
            "SELECT id, trace_id, service_name, latency_ms, heap_used_mb, status FROM trace_metrics WHERE service_name = ? ORDER BY id DESC LIMIT ?";
    private static final String SELECT_SLOW_TRACES_SQL =
            "SELECT id, trace_id, service_name, latency_ms, heap_used_mb, status FROM trace_metrics WHERE latency_ms > ? ORDER BY latency_ms DESC LIMIT ?";
    private static final String DELETE_BY_ID_SQL = "DELETE FROM trace_metrics WHERE id = ?";

    private final String url;
    private final String user;
    private final String password;

    public TraceMetricDAO(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public TraceMetric save(TraceMetric metric) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, metric.getTraceId());
            ps.setString(2, metric.getServiceName());
            ps.setLong(3, metric.getLatencyMs());
            ps.setDouble(4, metric.getHeapUsedMb());
            ps.setString(5, metric.getStatus() != null ? metric.getStatus() : "COMPLETED");
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) metric.setId(keys.getLong(1));
            }
            return metric;
        }
    }

    public boolean completeTrace(long id, long finalLatencyMs, double finalHeapUsedMb) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(COMPLETE_TRACE_SQL)) {
            ps.setLong(1, finalLatencyMs);
            ps.setDouble(2, finalHeapUsedMb);
            ps.setLong(3, id);
            return ps.executeUpdate() > 0;
        }
    }

    public List<TraceMetric> findRecentByService(String serviceName, int limit) throws SQLException {
        List<TraceMetric> metrics = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_RECENT_BY_SERVICE_SQL)) {
            ps.setString(1, serviceName);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) metrics.add(mapRow(rs));
            }
        }
        return metrics;
    }

    public List<TraceMetric> findSlowTraces(long thresholdMs, int limit) throws SQLException {
        List<TraceMetric> slowTraces = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_SLOW_TRACES_SQL)) {
            ps.setLong(1, thresholdMs);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) slowTraces.add(mapRow(rs));
            }
        }
        return slowTraces;
    }

    public boolean deleteById(long id) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_BY_ID_SQL)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private TraceMetric mapRow(ResultSet rs) throws SQLException {
        TraceMetric metric = new TraceMetric();
        metric.setId(rs.getLong("id"));
        metric.setTraceId(rs.getString("trace_id"));
        metric.setServiceName(rs.getString("service_name"));
        metric.setLatencyMs(rs.getLong("latency_ms"));
        metric.setHeapUsedMb(rs.getDouble("heap_used_mb"));
        metric.setStatus(rs.getString("status"));
        return metric;
    }
}
