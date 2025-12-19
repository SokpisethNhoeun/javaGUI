package com.student.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    // SQL Server configuration
    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=StudentDB;encrypt=true;trustServerCertificate=true";
    private static final String USERNAME = "sa";
    private static final String PASSWORD = "admin";

    static {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            System.out.println("✅ SQL Server JDBC Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ SQL Server JDBC Driver not found!");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        try {
            Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            System.out.println("✅ Connected to SQL Server successfully");
            return conn;
        } catch (SQLException e) {
            System.err.println("❌ Connection failed: " + e.getMessage());
            throw e;
        }
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            System.out.println("✅ Connection test: PASSED");
            return true;
        } catch (SQLException e) {
            System.err.println("❌ Connection test: FAILED - " + e.getMessage());
            return false;
        }
    }

    public static void initializeDatabase() {
        System.out.println("\n=== Initializing SQL Server Database ===");

        try {
            // First connect to master database
            String masterURL = "jdbc:sqlserver://localhost:1433;databaseName=master;encrypt=true;trustServerCertificate=true";
            Connection masterConn = DriverManager.getConnection(masterURL, USERNAME, PASSWORD);

            // Create database if not exists
            String createDbSQL = "IF NOT EXISTS (SELECT * FROM sys.databases WHERE name = 'StudentDB') " +
                    "CREATE DATABASE StudentDB";

            try (var stmt = masterConn.createStatement()) {
                stmt.executeUpdate(createDbSQL);
                System.out.println("✅ Database 'StudentDB' created");
            }

            masterConn.close();

            // Now connect to StudentDB and create table
            try (Connection conn = getConnection();
                 var stmt = conn.createStatement()) {

                // Create table if not exists
                String createTableSQL = """
                    IF NOT EXISTS (SELECT * FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'StudentTbl')
                    BEGIN
                        CREATE TABLE StudentTbl (
                            StudentID INT IDENTITY(1,1) PRIMARY KEY,
                            FirstName NVARCHAR(50) NOT NULL,
                            LastName NVARCHAR(50) NOT NULL,
                            LatinName VARCHAR(50) NOT NULL,
                            Gender NVARCHAR(5) NOT NULL,
                            DOB DATETIME NOT NULL,
                            POB NVARCHAR(MAX) NOT NULL,
                            Address NVARCHAR(MAX) NOT NULL,
                            Phone VARCHAR(10) NOT NULL,
                            Email VARCHAR(50) NOT NULL
                        );
                    END
                    """;

                stmt.executeUpdate(createTableSQL);
                System.out.println("✅ Table 'StudentTbl' created");

                // Check if table has data
                var countRs = stmt.executeQuery("SELECT COUNT(*) as count FROM StudentTbl");
                countRs.next();
                int rowCount = countRs.getInt("count");

                if (rowCount == 0) {
                    // Insert sample data
                    String insertSQL = """
                        INSERT INTO StudentTbl (FirstName, LastName, LatinName, Gender, DOB, POB, Address, Phone, Email)
                        VALUES 
                            (N'ជួន', N'ណាត', 'Chhoun Nath', N'ប្រុស', '2000-01-15', N'ភ្នំពេញ', N'១២៣ ផ្លូវព្រះមុន្នីវង្ស', '012345678', 'chhoun@email.com'),
                            (N'ស៊ុន', N'ណាត', 'Soun Nath', N'ស្រី', '2001-03-20', N'សៀមរាប', N'៤៥៦ ផ្លូវអង្គរ', '023456789', 'soun@email.com');
                        """;

                    int insertedRows = stmt.executeUpdate(insertSQL);
                    System.out.println("✅ Sample data inserted (" + insertedRows + " records)");
                }

                System.out.println("✅ Database initialization completed!");

            }

        } catch (SQLException e) {
            System.err.println("❌ Database initialization failed: " + e.getMessage());
        }
    }
}