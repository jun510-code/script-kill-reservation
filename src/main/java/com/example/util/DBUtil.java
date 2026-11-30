package com.example.util;

import java.sql.*;

/**
 * 数据库工具：连接参数优先级为 JVM 参数(-Ddb.url 等) > 环境变量 > 开发默认值。
 * 生产模式（APP_ENV=prod）下禁止使用默认口令，必须由外部注入 DB_PASSWORD。
 */
public class DBUtil {

    private static final String URL = value("db.url", "DB_URL",
            "jdbc:mysql://127.0.0.1:3307/script_kill?useSSL=false&serverTimezone=Asia/Shanghai"
            + "&characterEncoding=utf8&allowPublicKeyRetrieval=true");
    private static final String USER = value("db.user", "DB_USER", "root");
    private static final String PASSWORD = password();

    private static String value(String prop, String key, String def) {
        String p = System.getProperty(prop);
        if (p != null && !p.trim().isEmpty()) {
            return p.trim();
        }
        String v = System.getenv(key);
        return (v == null || v.trim().isEmpty()) ? def : v.trim();
    }

    /** 口令不接受源码里的默认值兜底：生产模式必须显式注入 */
    private static String password() {
        String injected = value("db.password", "DB_PASSWORD", null);
        if (injected != null) {
            return injected;
        }
        String appEnv = value("app.env", "APP_ENV", "dev");
        if (!"dev".equalsIgnoreCase(appEnv)) {
            throw new IllegalStateException(
                    "未注入数据库口令：请设置环境变量 DB_PASSWORD 或 JVM 参数 -Ddb.password");
        }
        return "123456";
    }

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("MySQL 驱动加载失败：" + e.getMessage());
        }
    }

    private DBUtil() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void close(Connection conn, PreparedStatement ps, ResultSet rs) {
        try { if (rs != null) rs.close(); } catch (SQLException e) { e.printStackTrace(); }
        try { if (ps != null) ps.close(); } catch (SQLException e) { e.printStackTrace(); }
        try { if (conn != null) conn.close(); } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void close(Connection conn, PreparedStatement ps) {
        close(conn, ps, null);
    }
}
