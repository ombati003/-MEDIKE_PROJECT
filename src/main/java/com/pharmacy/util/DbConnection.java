package com.pharmacy.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DbConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/medike";
    private static final String USER = "root";
    private static final String PASSWORD = "Pass_1234";

    private static boolean connectionLogged = false;
    private static final Logger LOGGER = Logger.getLogger(DbConnection.class.getName());

    public static Connection getConnection() {
        try {
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);

            // Log the connection only once
            if (!connectionLogged) {
                LOGGER.log(Level.INFO, "Database connection successful.");
                connectionLogged = true;
            }

            return connection;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to connect to the database.", e);
            return null;  
        }
    }
}