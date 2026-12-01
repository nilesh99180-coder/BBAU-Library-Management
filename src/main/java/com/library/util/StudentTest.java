package com.library.util;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class StudentTest {

    public static void main(String[] args) {

        String sql = "INSERT INTO students "
                   + "(name, email, phone, roll_number, password_hash) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "Test Student");
            ps.setString(2, "teststudent@example.com");
            ps.setString(3, "9999999999");
            ps.setString(4, "TEST001");
            ps.setString(5, "test_hash_placeholder");

            int rows = ps.executeUpdate();

            System.out.println(rows + " student record inserted.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}