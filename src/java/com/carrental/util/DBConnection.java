package com.carrental.util;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    public static Connection getConnection() {
        Connection conn = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Lấy từ Environment Variables trên Render (ưu tiên) hoặc fallback về TiDB Cloud
            String host = System.getenv("DB_HOST") != null ? System.getenv("DB_HOST") : "gateway01.ap-southeast-1.prod.aws.tidbcloud.com";
            String port = System.getenv("DB_PORT") != null ? System.getenv("DB_PORT") : "4000";
            String dbName = System.getenv("DB_NAME") != null ? System.getenv("DB_NAME") : "car_rental";
            String user = System.getenv("DB_USER") != null ? System.getenv("DB_USER") : "4KuUfxLNaCagrXY.root";
            String pass = System.getenv("DB_PASSWORD") != null ? System.getenv("DB_PASSWORD") : "MAT_KHAU_TIDB_CUA_BAN";

            // BẮT BUỘC có sslMode=REQUIRED và useSSL=true cho TiDB Cloud
            String url = "jdbc:mysql://" + host + ":" + port + "/" + dbName 
                       + "?useSSL=true&requireSSL=true&sslMode=REQUIRED&useUnicode=true&characterEncoding=UTF-8";

            conn = DriverManager.getConnection(url, user, pass);
        } catch (Exception e) {
            e.printStackTrace(); // Xem lỗi chi tiết trong tab Logs của Render
        }
        return conn;
    }
}
/*package com.carrental.util;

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
        "jdbc:mysql://localhost:4000/car_rental?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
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
}*/
