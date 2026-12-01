package com.library.interfaces;

import java.sql.SQLException;
import com.library.model.Librarian;

public interface LibrarianOperations {

    Librarian authenticate(String username, String password)
            throws SQLException;
}