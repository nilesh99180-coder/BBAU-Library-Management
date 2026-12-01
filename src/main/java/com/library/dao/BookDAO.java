
package com.library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.library.interfaces.BookOperations;
import com.library.model.Book;
import com.library.util.DBConnection;

public class BookDAO implements BookOperations {

    @Override
    public boolean addBook(Book book) throws SQLException {

        String sql = "INSERT INTO books "
                + "(title, author, category, quantity) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getCategory());
            ps.setInt(4, book.getQuantity());

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Book> getAllBooks() throws SQLException {

        List<Book> books = new ArrayList<>();

        String sql = "SELECT book_id, title, author, category, quantity "
                + "FROM books ORDER BY book_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Book book = new Book(
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("category"),
                        rs.getInt("quantity")
                );

                books.add(book);
            }
        }

        return books;
    }
    @Override
    public List<Book> searchBooks(String keyword) throws SQLException {

        List<Book> books = new ArrayList<>();

        String sql = "SELECT book_id, title, author, category, quantity "
                + "FROM books WHERE title LIKE ? OR author LIKE ? "
                + "OR category LIKE ? ORDER BY book_id ASC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String searchValue = "%" + keyword.trim() + "%";

            ps.setString(1, searchValue);
            ps.setString(2, searchValue);
            ps.setString(3, searchValue);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Book book = new Book(
                            rs.getInt("book_id"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getString("category"),
                            rs.getInt("quantity")
                    );

                    books.add(book);
                }
            }
        }

        return books;
    }
    @Override
    public boolean updateBook(Book book) throws SQLException {

        String sql = "UPDATE books SET title=?, author=?, "
                + "category=?, quantity=? WHERE book_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getCategory());
            ps.setInt(4, book.getQuantity());
            ps.setInt(5, book.getBookId());

            return ps.executeUpdate() > 0;
        }
    }
    @Override
    public boolean deleteBook(int bookId) throws SQLException {

        try (Connection con = DBConnection.getConnection()) {

            // Check whether this book has any transaction
            String checkSql =
                    "SELECT COUNT(*) FROM transactions WHERE book_id = ?";

            try (PreparedStatement check = con.prepareStatement(checkSql)) {

                check.setInt(1, bookId);

                try (ResultSet rs = check.executeQuery()) {

                    rs.next();

                    if (rs.getInt(1) > 0) {
                        return false;
                    }
                }
            }

            // Delete book only if no transaction exists
            String deleteSql = "DELETE FROM books WHERE book_id = ?";

            try (PreparedStatement ps = con.prepareStatement(deleteSql)) {

                ps.setInt(1, bookId);

                return ps.executeUpdate() > 0;
            }
        }
    }
    @Override
    public Book getBookById(int bookId) throws SQLException {

        String sql = "SELECT book_id, title, author, category, quantity "
                + "FROM books WHERE book_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Book(
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("category"),
                        rs.getInt("quantity")
                    );
                }
            }
        }

        return null;
    }
}
