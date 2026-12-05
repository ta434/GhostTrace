package com.ghosttrace;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class InsertMetricCheck {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/ghosttrace";
        String user = "ghost_admin";
        String password = "secret";

        String sql = "INSERT INTO trace_metrics "
                + "(trace_id, service_name, latency_ms, heap_used) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, "tr-101");
            ps.setString(2, "checkout-service");
            ps.setLong(3, 245);
            ps.setDouble(4, 512.5);

            int rowsAffected = ps.executeUpdate();
            System.out.println("Rows inserted: " + rowsAffected);

        } catch (SQLException e) {
            System.out.println("SQL Exception: " + e.getMessage());
        }
    }
}
