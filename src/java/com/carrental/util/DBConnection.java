
package com.carrental.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static String getEnv(String key, String fallback) {
        String value = System.getenv(key);
        return (value == null || value.isBlank())
                ? fallback : value;
    }

    private static final String URL = getEnv(
        "DB_URL",
        "mysql://4KuUfxLNaCagrXY.root:<PASSWORD>@gateway01.ap-southeast-1.prod.aws.tidbcloud.com:4000/car_rental"
    );

    private static final String USER =
        getEnv("DB_USER", "root");

    private static final String PASSWORD =
        getEnv("DB_PASSWORD", "");

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            return DriverManager.getConnection(
                URL, USER, PASSWORD
            );

        } catch (ClassNotFoundException e) {
            throw new SQLException(
                "Khong tim thay MySQL Driver", e
            );
        }
    }

    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
