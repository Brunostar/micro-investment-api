package com.microinvest.api.support;

import java.sql.DriverManager;

/**
 * Detects the Docker Compose Postgres instance (default host port 15432).
 */
public final class LocalPostgresAvailability {

    private static final String JDBC_URL =
            System.getProperty(
                    "integration.jdbc.url",
                    System.getenv().getOrDefault(
                            "INTEGRATION_JDBC_URL", "jdbc:postgresql://localhost:15432/microinvest"));
    private static final String USER =
            System.getProperty(
                    "integration.jdbc.username",
                    System.getenv().getOrDefault("INTEGRATION_JDBC_USERNAME", "microinvest"));
    private static final String PASSWORD =
            System.getProperty(
                    "integration.jdbc.password",
                    System.getenv().getOrDefault("INTEGRATION_JDBC_PASSWORD", "microinvest"));

    private LocalPostgresAvailability() {}

    public static boolean isAvailable() {
        try (var connection = DriverManager.getConnection(JDBC_URL, USER, PASSWORD)) {
            return connection.isValid(2);
        } catch (Exception ignored) {
            return false;
        }
    }

    public static String jdbcUrl() {
        return JDBC_URL;
    }

    public static String username() {
        return USER;
    }

    public static String password() {
        return PASSWORD;
    }
}
