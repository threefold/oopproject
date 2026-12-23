package com.marketplace.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

// Utility class: opens the connection to the MySQL database in XAMPP.
// Only this class knows the database URL, username and password,
// so if your XAMPP settings change you edit them HERE only.
public class DatabaseConnection {

    // ---- EDIT THESE 4 LINES IF YOUR XAMPP SETTINGS ARE DIFFERENT ----
    private static final String URL = "jdbc:mysql://localhost:3306/myoop";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    // Returns a live Connection object, or throws a RuntimeException
    // with a clear message if XAMPP/MySQL is not running.
    public static Connection getConnection() {
        Connection connection = null;
        try {
            // Load the MySQL driver from the mysql-connector-j jar
            Class.forName(DRIVER);

            // Open the connection to the myoop database
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (Exception e) {
            // Turn any error into a simple message shown in the GUI
            throw new RuntimeException("Cannot connect to database. "
                    + "Is XAMPP MySQL running? (" + e.getMessage() + ")");
        }
        return connection;
    }

    // Shared clean-up helper used by every controller in the finally block.
    // Any of the three parameters may be null and will be skipped.
    public static void close(Connection connection, PreparedStatement statement, ResultSet resultSet) {
        try {
            if (resultSet != null) {
                resultSet.close();
            }
        } catch (Exception e) {
            System.out.println("Close resultSet error: " + e.getMessage());
        }
        try {
            if (statement != null) {
                statement.close();
            }
        } catch (Exception e) {
            System.out.println("Close statement error: " + e.getMessage());
        }
        try {
            if (connection != null) {
                connection.close();
            }
        } catch (Exception e) {
            System.out.println("Close connection error: " + e.getMessage());
        }
    }
}
