package com.foodorder.util;

import java.net.URI;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Plain JDBC connection factory. Reads Heroku's DATABASE_URL
 * (postgres://user:pass@host:port/db) and converts it to a JDBC URL.
 * Falls back to a local database for development.
 */
public final class DBUtil {

    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
        String dbUrl = System.getenv("DATABASE_URL");
        if (dbUrl != null && !dbUrl.isBlank()) {
            try {
                URI uri = new URI(dbUrl);
                String[] userInfo = uri.getUserInfo().split(":", 2);
                USER = userInfo[0];
                PASSWORD = userInfo.length > 1 ? userInfo[1] : "";
                URL = "jdbc:postgresql://" + uri.getHost() + ":" + uri.getPort() + uri.getPath()
                        + "?sslmode=require";
            } catch (Exception e) {
                throw new ExceptionInInitializerError(e);
            }
        } else {
            URL = "jdbc:postgresql://localhost:5432/foodorder";
            USER = System.getProperty("db.user", "postgres");
            PASSWORD = System.getProperty("db.password", "postgres");
        }
    }

    private DBUtil() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
