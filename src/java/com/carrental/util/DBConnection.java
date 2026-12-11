package com.carrental.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Database connection configured exclusively through environment variables. */
public final class DBConnection {
    private DBConnection() { }

    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? fallback : value.trim();
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url = System.getenv("DB_URL");
            if (url == null || url.isBlank()) {
                String host = env("DB_HOST", "localhost");
                String port = env("DB_PORT", "4000");
                String database = env("DB_NAME", "car_rental");
                String sslMode = env("DB_SSL_MODE", "REQUIRED");
                url = "jdbc:mysql://" + host + ":" + port + "/" + database
                    + "?sslMode=" + sslMode
                    + "&useUnicode=true&characterEncoding=UTF-8"
                    + "&serverTimezone=UTC";
            }
            String user = env("DB_USER", "root");
            String password = env("DB_PASSWORD", "");
            return DriverManager.getConnection(url, user, password);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Không tìm thấy MySQL Connector/J trong WEB-INF/lib.", e);
        }
    }
}
