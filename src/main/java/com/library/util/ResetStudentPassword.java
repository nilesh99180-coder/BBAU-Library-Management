package com.library.util;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class ResetStudentPassword {

    public static void main(String[] args) {

        String rollNumber = "TEST001";
        String password = "Student#321";

        try {
            String hashedPassword =
                    PasswordUtil.hashPassword(password);

            String sql = "UPDATE students SET password_hash = ? "
                       + "WHERE roll_number = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, hashedPassword);
                ps.setString(2, rollNumber);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    System.out.println("Password updated successfully!");
                } else {
                    System.out.println("Student not found!");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}