package com.library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.library.interfaces.LibrarianOperations;
import com.library.model.Librarian;
import com.library.util.DBConnection;
import com.library.util.PasswordUtil;

public class LibrarianDAO implements LibrarianOperations {

    @Override
    public Librarian authenticate(String username, String password)
            throws SQLException {

        String sql = "SELECT librarian_id, name, username, password_hash "
                + "FROM librarians WHERE username = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String passwordHash = rs.getString("password_hash");

                    if (PasswordUtil.verifyPassword(password, passwordHash)) {

                        return new Librarian(
                                rs.getInt("librarian_id"),
                                rs.getString("name"),
                                null,
                                rs.getString("username")
                        );
                    }
                }
            }

        } catch (SQLException e) {
            throw e;
        } catch (Exception e) {
            throw new SQLException("Librarian authentication failed.", e);
        }

        return null;
    }
}