
package com.library.interfaces;

import java.util.List;
import java.sql.SQLException;
import com.library.model.Book;

public interface BookOperations {

    boolean addBook(Book book) throws SQLException;

    List<Book> getAllBooks() throws SQLException;

    List<Book> searchBooks(String keyword) throws SQLException;
    
    boolean updateBook(Book book) throws SQLException;
    
    boolean deleteBook(int bookId) throws SQLException;
    
    Book getBookById(int bookId) throws SQLException;
}
