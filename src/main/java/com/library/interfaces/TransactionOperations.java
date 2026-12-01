
package com.library.interfaces;

import com.library.model.TransactionRecord;

import java.sql.SQLException;
import java.util.List;

import com.library.model.Book;
import com.library.model.IssuedBook;

public interface TransactionOperations {

    List<Book> getAvailableBooks() throws SQLException;

    boolean issueBook(int bookId, int studentId) throws SQLException;

    boolean returnBook(int transactionId, int studentId)
            throws SQLException;

    boolean librarianReturnBook(int transactionId)
            throws SQLException;

    List<IssuedBook> getMyIssuedBooks(int studentId, String view)
            throws SQLException;
    
    List<TransactionRecord> getAllTransactions() throws SQLException;
}
