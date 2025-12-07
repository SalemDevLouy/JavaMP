package com.example.cloudmp.repo;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * DBConnection - simple JDBC connection provider.
 * Reads configuration from src/main/resources/config.properties.
 * Environment variables with same names (DB_URL, DB_USER, DB_PASSWORD) override properties.
 */
public class DBConnection {
    private static final String CONFIG_FILE = "/config.properties";

    private static String url;
    private static String user;
    private static String password;

    static {
        try (InputStream in = DBConnection.class.getResourceAsStream(CONFIG_FILE)) {
            Properties p = new Properties();
            if (in != null) {
                p.load(in);
                url = p.getProperty("db.url");
                user = p.getProperty("db.user");
                password = p.getProperty("db.password");
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not load config.properties: " + e.getMessage());
        }

        // Allow environment variables to override
        String envUrl = System.getenv("DB_URL");
        String envUser = System.getenv("DB_USER");
        String envPassword = System.getenv("DB_PASSWORD");
        if (envUrl != null && !envUrl.isBlank()) url = envUrl;
        if (envUser != null && !envUser.isBlank()) user = envUser;
        if (envPassword != null && !envPassword.isBlank()) password = envPassword;
    }

    public static Connection getConnection() throws SQLException {
        if (url == null || user == null) {
            throw new SQLException("Database configuration is missing. Please set config.properties or environment variables.");
        }
        return DriverManager.getConnection(url, user, password);
    }
}
