package com.driveelite.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Database connection manager for MySQL using HikariCP.
 * Provides a central point for obtaining database connections from a pool.
 * Configuration is loaded from db.properties on the classpath.
 */
public class DBConnection {

    private static final Logger logger = LoggerFactory.getLogger(DBConnection.class);
    private static HikariDataSource dataSource;

    static {
        try {
            // Load configuration from properties file
            Properties props = new Properties();
            try (InputStream is = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
                if (is == null) {
                    throw new RuntimeException("db.properties not found on classpath!");
                }
                props.load(is);
            }

            String url      = props.getProperty("db.url");
            String initUrl  = props.getProperty("db.init.url");
            String user     = props.getProperty("db.username");
            String password = props.getProperty("db.password");
            String driver   = props.getProperty("db.driver");

            // 1. Force Database Creation using standard JDBC first
            Class.forName(driver);
            try (java.sql.Connection initConn = java.sql.DriverManager.getConnection(initUrl, user, password);
                 java.sql.Statement stmt = initConn.createStatement()) {
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS driveelite");
                logger.info("[DriveElite] Database verified/created successfully.");
            }

            // 2. Initialize HikariCP
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(url);
            config.setUsername(user);
            config.setPassword(password);
            config.setDriverClassName(driver);

            // Pool configuration from properties
            config.setMaximumPoolSize(Integer.parseInt(props.getProperty("db.pool.maxSize", "10")));
            config.setMinimumIdle(Integer.parseInt(props.getProperty("db.pool.minIdle", "2")));
            config.setIdleTimeout(Long.parseLong(props.getProperty("db.pool.idleTimeout", "30000")));
            config.setConnectionTimeout(Long.parseLong(props.getProperty("db.pool.connectionTimeout", "10000")));
            config.setMaxLifetime(Long.parseLong(props.getProperty("db.pool.maxLifetime", "1800000")));

            dataSource = new HikariDataSource(config);
            logger.info("[DriveElite] HikariCP Connection Pool initialized.");
        } catch (IOException e) {
            logger.error("ERROR: Failed to load db.properties.", e);
        } catch (Exception e) {
            logger.error("ERROR: Failed to initialize HikariCP connection pool.", e);
        }
    }

    private DBConnection() {}

    /**
     * Returns a connection to the MySQL database from the HikariCP pool.
     */
    public static Connection getConnection() throws SQLException {
        if (dataSource == null) {
            throw new SQLException("HikariDataSource is not initialized.");
        }
        return dataSource.getConnection();
    }
}
