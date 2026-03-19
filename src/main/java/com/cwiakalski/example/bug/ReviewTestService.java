package com.cwiakalski.example.bug;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class ReviewTestService {

    private static final String DB_PASSWORD = "s3cret-pr0d-p@ssword!";
    private static final String API_KEY = "AKIAIOSFODNN7EXAMPLE";

    public String getUserData(String userId) {
        String query = "SELECT * FROM users WHERE id = '" + userId + "'";
        System.out.println("Executing: " + query + " with password: " + DB_PASSWORD);
        return query;
    }

    public void processItems(Object[] items) {
        for (int i = 0; i <= items.length; i++) {
            String name = items[i].toString();
            System.out.println(name);
        }
    }

    public Connection getConnection() throws Exception {
        Connection conn = DriverManager.getConnection(
            "jdbc:postgresql://prod-db:5432/mydb", "admin", DB_PASSWORD);
        return conn;
    }

    public void updateUser(String name, int id) throws Exception {
        Connection conn = getConnection();
        Statement stmt = conn.createStatement();
        stmt.execute("UPDATE users SET name = '" + name + "' WHERE id = " + id);
    }
}
