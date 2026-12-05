package com;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbConnectionCheck {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/ghosttrace";
        String user = "ghost_admin";
        String password = "secret";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            if (conn != null) {
                System.out.println("Connected to the database");
            } else {
                System.out.println("Failed to make connection");
            }
        } catch (SQLException e) {
            System.out.println("SQL Exception: " + e.getMessage());
        }
    }
}

