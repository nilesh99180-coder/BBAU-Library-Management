
package com.library.util;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class CreateLibrarian {

    public static void main(String[] args) throws Exception {

        String username = "librarian1";
        String password = "ChangeMe123!";

        String hashedPassword =
                PasswordUtil.hashPassword(password);

        String sql =
                "UPDATE librarians SET password_hash = ? "
              + "WHERE username = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, hashedPassword);
            ps.setString(2, username);

            int rows = ps.executeUpdate();

            if (rows == 1) {
                System.out.println(
                        "Librarian password saved securely.");
            } else {
                System.out.println(
                        "Librarian username not found.");
            }
        }
    }
}
