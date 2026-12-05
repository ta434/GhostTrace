package com.ghosttrace;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class UpdateDeleteMetricCheck {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/ghosttrace";
        String user = "ghost_admin";
        String password = "secret";
        String updateSql = "UPDATE trace_metrics SET latency_ms = ? WHERE id = ?";
        String deleteSql = "DELETE FROM trace_metrics WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement updatePs = conn.prepareStatement(updateSql);
             PreparedStatement deletePs = conn.prepareStatement(deleteSql)) {

            updatePs.setLong(1, 310);
            updatePs.setLong(2, 1);
            int updatedRows = updatePs.executeUpdate();
            System.out.println("Rows updated: " + updatedRows);

            deletePs.setLong(1, 2);
            int deletedRows = deletePs.executeUpdate();
            System.out.println("Rows deleted: " + deletedRows);

        } catch (SQLException e) {
            System.out.println("SQL Exception: " + e.getMessage());
        }
    }
}
