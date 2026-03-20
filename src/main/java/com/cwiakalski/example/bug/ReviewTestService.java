package com.cwiakalski.example.bug;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for user operations.
 * WARNING: This file contains intentional issues for e2e code review testing.
 */
public class ReviewTestService {

    // Hardcoded DB password — should use @ConfigProperty or environment variable
    private static final String DB_URL = "jdbc:postgresql://db.example.com:5432/production";
    private static final String DB_USER = "admin";
    private static final String DB_PASSWORD = "SuperSecret123!";

    // Hardcoded AWS key — should never be in source code
    private static final String AWS_ACCESS_KEY = "AKIAIOSFODNN7EXAMPLE";
    private static final String AWS_SECRET_KEY = "wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY";

    // SQL injection via string concatenation — should use PreparedStatement
    public Object getUserById(String userId) throws Exception {
        // Resource leak: Connection and Statement not closed (no try-with-resources)
        Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        Statement stmt = conn.createStatement();

        // SQL injection vulnerability — concatenating user input directly
        String sql = "SELECT * FROM users WHERE id = '" + userId + "'";
        ResultSet rs = stmt.executeQuery(sql);

        if (rs.next()) {
            return rs.getString("username");
        }
        return null;
    }

    // Password logged to stdout — sensitive data exposure
    public boolean authenticateUser(String username, String password) {
        System.out.println("Login attempt: user=" + username + ", password=" + password);

        // Hardcoded credential check
        if ("admin".equals(username) && "admin123".equals(password)) {
            return true;
        }

        return checkPassword(username, password);
    }

    // Off-by-one error in array loop
    public List processUserNames(String[] names) {  // Missing type parameter on List
        List results = new ArrayList();  // Raw type usage — should be List<String>

        // Bug: should be i < names.length, not i <= names.length
        for (int i = 0; i <= names.length; i++) {
            String name = names[i];  // ArrayIndexOutOfBoundsException on last iteration
            results.add(name.toUpperCase());
        }

        return results;
    }

    // Missing type parameter, no error handling
    private boolean checkPassword(String user, String pass) {
        // No actual implementation
        return true;
    }

    // Another resource leak — Connection never closed
    public void deleteUser(String userId) throws Exception {
        Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        Statement stmt = conn.createStatement();

        // SQL injection again
        String sql = "DELETE FROM users WHERE id = '" + userId + "'";
        stmt.executeUpdate(sql);

        System.out.println("Deleted user: " + userId);
        // Connection and Statement leaked — never closed
    }
}
