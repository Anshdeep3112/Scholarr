package com.scholarbridge.util;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Creates and tests connections to the local ScholarBridge MySQL database. */
public final class DBConnection {
    private static final String SERVER_URL =
            "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String URL =
            "jdbc:mysql://localhost:3306/scholarbridge?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER =
            System.getenv().getOrDefault("SCHOLARBRIDGE_DB_USER", "root");
    private static final String PASSWORD =
            System.getenv().getOrDefault("SCHOLARBRIDGE_DB_PASSWORD", "");

    private DBConnection() { }

    /** Creates missing database objects from schema.sql without deleting existing records. */
    public static void initializeDatabase() throws Exception {
        Path schemaPath = Path.of("src", "main", "resources", "schema.sql");
        if (!Files.exists(schemaPath)) {
            throw new IllegalStateException("schema.sql was not found. Run ScholarBridge from its project folder.");
        }
        String script = Files.readString(schemaPath, StandardCharsets.UTF_8);
        script = script.replaceAll("(?m)^\\s*--.*$", "");
        try (Connection connection = DriverManager.getConnection(SERVER_URL, USER, PASSWORD);
             Statement statement = connection.createStatement()) {
            for (String sql : script.split(";")) {
                String command = sql.trim();
                if (!command.isEmpty()) statement.execute(command);
            }
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void testConnection() throws SQLException {
        try (Connection ignored = getConnection()) {
            System.out.println("MySQL connection successful.");
        }
    }
}
