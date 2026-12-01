package com.library.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import com.mysql.cj.jdbc.Driver;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/bbau_library";
    private static final String USER = "root";
    private static final String PASSWORD = "Mysql@225";

    public static Connection getConnection() throws SQLException {
    	DriverManager.registerDriver(new Driver());
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void main(String[] args) {
        try (Connection con = getConnection()) {
            System.out.println("Database connected successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}