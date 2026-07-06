package com.swiggyclone.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Central place that opens a JDBC connection to the MySQL database.
 *
 * IMPORTANT: change DB_USER / DB_PASSWORD below to match your local MySQL setup.
 * You must also copy mysql-connector-j-x.x.x.jar into WebContent/WEB-INF/lib
 * (see README.md for the download link) and add it to the project's Build Path.
 */
public class DBConnection {

    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/swiggy_clone?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "12345"; // <-- change this

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC Driver not found. Did you add the connector JAR to WEB-INF/lib?");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
}
