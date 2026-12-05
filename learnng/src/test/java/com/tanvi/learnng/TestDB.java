package com.tanvi.learnng;
import java.sql.*;

public class TestDB {
    public static void main(String[] args) {
        // Load driver and perform DB operations with exception handling
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            //establishing connection 
            String url = "jdbc:mysql://localhost:3306/Learningdb";
            String user = "root";
            String password = "Chotugabbu@123";
            Connection con = DriverManager.getConnection(url, user, password);
            Statement stmt = con.createStatement();
            String sql = "INSERT INTO studentinfo(id, sname, sage, scity) VALUES(1, 'Rohan', 17, 'Bengaluru')";
            stmt.executeUpdate(sql);
            stmt.close();
            con.close();
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}