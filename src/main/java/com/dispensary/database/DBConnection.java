package com.dispensary.database;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Central JDBC connection factory.
 *
 * <p>Configuration is read from {@code db.properties} on the classpath and can
 * be overridden by the environment variables {@code DB_URL}, {@code DB_USER}
 * and {@code DB_PASSWORD} (handy for CI / containers).
 */
public final class DBConnection {

    private static final String url;
    private static final String user;
    private static final String password;

    static {
        Properties props = new Properties();
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Failed to load db.properties: " + e.getMessage());
        }

        url = env("DB_URL", props.getProperty("db.url", "jdbc:postgresql://localhost:5432/dispensary_db"));
        user = env("DB_USER", props.getProperty("db.user", "dispensary"));
        password = env("DB_PASSWORD", props.getProperty("db.password", "dispensary"));

        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("PostgreSQL JDBC driver not found on classpath.");
        }
    }

    private DBConnection() {
    }

    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? fallback : value;
    }

    /** @return a new live database connection. Caller is responsible for closing it. */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Runs {@code schema.sql} (from the classpath) to create the tables if they
     * do not already exist. Safe to call on every startup.
     */
    public static void initializeSchema() throws SQLException {
        String sql = readResource("schema.sql");
        if (sql == null || sql.isBlank()) {
            return;
        }
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }

    private static String readResource(String name) {
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream(name)) {
            if (in == null) {
                return null;
            }
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append('\n');
                }
            }
            return sb.toString();
        } catch (IOException e) {
            throw new RuntimeException("Failed to read resource " + name, e);
        }
    }
}
