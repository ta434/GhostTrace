package com.ghosttrace;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SelectMetricsCheck {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/ghosttrace";
        String user = "ghost_admin";
        String password = "secret";
        String sql = "SELECT id, trace_id, service_name, latency_ms, heap_used "
                + "FROM trace_metrics WHERE service_name = ? ORDER BY id ASC";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "checkout-service");

            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("--- Metrics for checkout-service ---");

                while (rs.next()) {
                    long id = rs.getLong("id");
                    String traceId = rs.getString("trace_id");
                    String service = rs.getString("service_name");
                    long latency = rs.getLong("latency_ms");
                    double heap = rs.getDouble("heap_used");

                    System.out.println("ID: " + id
                            + ", Trace ID: " + traceId
                            + ", Service: " + service
                            + ", Latency: " + latency
                            + ", Heap Used: " + heap);
                }
            }

        } catch (SQLException e) {
            System.out.println("SQL Exception: " + e.getMessage());
        }
    }
}
