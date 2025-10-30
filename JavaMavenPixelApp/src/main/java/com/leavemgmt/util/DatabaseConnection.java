package com.leavemgmt.util;
import com.leavemgmt.model.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Database connection utility for SQL Server
 */
public class DatabaseConnection {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnection.class);
    
    // Database configuration - MODIFY THESE VALUES FOR YOUR ENVIRONMENT
    private static final String DB_SERVER = "localhost";
    private static final String DB_PORT = "1433";
    private static final String DB_NAME = "LeaveManagementSystem";
    private static final String DB_USER = "sa"; // Change to your SQL Server username
    private static final String DB_PASSWORD = "123456"; // Change to your SQL Server password
    
    private static final String JDBC_URL = String.format(
        "jdbc:sqlserver://%s:%s;databaseName=%s;encrypt=false;trustServerCertificate=true",
        DB_SERVER, DB_PORT, DB_NAME
    );
    
    static {
        try {
            // Load SQL Server JDBC driver
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            logger.info("SQL Server JDBC Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            logger.error("SQL Server JDBC Driver not found", e);
            throw new RuntimeException("SQL Server JDBC Driver not found", e);
        }
    }
    
    /**
     * Get a database connection
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        try {
            Connection conn = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASSWORD);
            logger.debug("Database connection established");
            return conn;
        } catch (SQLException e) {
            logger.error("Failed to connect to database: " + JDBC_URL, e);
            throw e;
        }
    }
    
    /**
     * Test database connection
     * @return true if connection successful
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            logger.error("Connection test failed", e);
            return false;
        }
    }
    
    /**
     * Close database connection safely
     * @param conn Connection to close
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
                logger.debug("Database connection closed");
            } catch (SQLException e) {
                logger.error("Error closing connection", e);
            }
        }
    }
    
    /**
     * Close AutoCloseable resource safely
     */
    public static void close(AutoCloseable resource) {
        if (resource != null) {
            try {
                resource.close();
            } catch (Exception e) {
                logger.error("Error closing resource", e);
            }
        }
    }
}
