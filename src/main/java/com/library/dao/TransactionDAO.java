
package com.library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.library.interfaces.TransactionOperations;
import com.library.model.Book;
import com.library.model.IssuedBook;
import com.library.model.TransactionRecord;
import com.library.util.DBConnection;

public class TransactionDAO implements TransactionOperations {

    @Override
    public List<Book> getAvailableBooks() throws SQLException {

        List<Book> books = new ArrayList<>();

        String sql = "SELECT book_id, title, author, category, quantity "
                   + "FROM books WHERE quantity > 0 ORDER BY title";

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
    public boolean issueBook(int bookId, int studentId)
            throws SQLException {

        String checkSql =
                "SELECT quantity FROM books WHERE book_id = ? FOR UPDATE";

        String insertSql =
                "INSERT INTO transactions "
              + "(book_id, student_id, issue_date, return_date, status) "
              + "VALUES (?, ?, CURRENT_DATE, NULL, 'Issued')";

        String updateSql =
                "UPDATE books SET quantity = quantity - 1 "
              + "WHERE book_id = ? AND quantity > 0";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                // Check book availability and lock its row
                try (PreparedStatement ps = con.prepareStatement(checkSql)) {

                    ps.setInt(1, bookId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next() || rs.getInt("quantity") <= 0) {
                            con.rollback();
                            return false;
                        }
                    }
                }

                // Insert issue transaction
                try (PreparedStatement ps = con.prepareStatement(insertSql)) {

                    ps.setInt(1, bookId);
                    ps.setInt(2, studentId);
                    ps.executeUpdate();
                }

                // Decrease available book quantity
                try (PreparedStatement ps = con.prepareStatement(updateSql)) {

                    ps.setInt(1, bookId);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                con.commit();
                return true;

            } catch (SQLException e) {

                con.rollback();
                throw e;
            }
        }
    }

    @Override
    public boolean returnBook(int transactionId, int studentId)
            throws SQLException {

        String checkSql =
                "SELECT book_id, issue_date FROM transactions "
              + "WHERE transaction_id = ? "
              + "AND student_id = ? AND status = 'Issued' FOR UPDATE";

        String returnSql =
                "UPDATE transactions SET status = 'Returned', "
              + "return_date = CURRENT_DATE, fine_amount = ? "
              + "WHERE transaction_id = ? "
              + "AND student_id = ? AND status = 'Issued'";

        String quantitySql =
                "UPDATE books SET quantity = quantity + 1 "
              + "WHERE book_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                int bookId;
                java.sql.Date issueDate;

                // Find the student's active issued book
                try (PreparedStatement ps = con.prepareStatement(checkSql)) {

                    ps.setInt(1, transactionId);
                    ps.setInt(2, studentId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        bookId = rs.getInt("book_id");
                        issueDate = rs.getDate("issue_date");
                    }
                }

                // Calculate late fine
                java.time.LocalDate issueLocalDate =
                        issueDate.toLocalDate();

                java.time.LocalDate today =
                        java.time.LocalDate.now();

                long totalDays =
                        java.time.temporal.ChronoUnit.DAYS.between(
                                issueLocalDate, today);

                long daysLate = Math.max(0, totalDays - 15);

                double fineAmount = daysLate * 10.0;

                // Update transaction as returned
                try (PreparedStatement ps = con.prepareStatement(returnSql)) {

                    ps.setDouble(1, fineAmount);
                    ps.setInt(2, transactionId);
                    ps.setInt(3, studentId);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                // Increase available book quantity
                try (PreparedStatement ps = con.prepareStatement(quantitySql)) {

                    ps.setInt(1, bookId);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("Book not found.");
                    }
                }

                con.commit();
                return true;

            } catch (SQLException e) {

                con.rollback();
                throw e;
            }
        }
    }

    @Override
    public List<IssuedBook> getMyIssuedBooks(int studentId, String view)
            throws SQLException {

        List<IssuedBook> issuedBooks = new ArrayList<>();

        String sql =
                "SELECT t.transaction_id, b.title, b.author, "
              + "t.issue_date, t.return_date, t.status, "
              + "DATE_ADD(t.issue_date, INTERVAL 15 DAY) AS due_date, "
              + "GREATEST(DATEDIFF("
              + "COALESCE(t.return_date, CURRENT_DATE), "
              + "DATE_ADD(t.issue_date, INTERVAL 15 DAY)), 0) "
              + "AS late_days "
              + "FROM transactions t "
              + "JOIN books b ON t.book_id = b.book_id "
              + "WHERE t.student_id = ? "
              + ("return".equals(view) ? "AND t.status = 'Issued' " : "")
              + "ORDER BY t.transaction_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    IssuedBook book = new IssuedBook(
                            rs.getInt("transaction_id"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getDate("issue_date"),
                            rs.getDate("due_date"),
                            rs.getDate("return_date"),
                            rs.getString("status"),
                            rs.getInt("late_days")
                    );

                    issuedBooks.add(book);
                }
            }
        }

        return issuedBooks;
    }

    @Override
    public boolean librarianReturnBook(int transactionId)
            throws SQLException {

        String checkSql =
                "SELECT book_id, issue_date FROM transactions "
              + "WHERE transaction_id = ? AND status = 'Issued' FOR UPDATE";

        String returnSql =
                "UPDATE transactions SET status = 'Returned', "
              + "return_date = CURRENT_DATE, fine_amount = ? "
              + "WHERE transaction_id = ? AND status = 'Issued'";

        String quantitySql =
                "UPDATE books SET quantity = quantity + 1 "
              + "WHERE book_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                int bookId;
                java.sql.Date issueDate;

                // Find active transaction
                try (PreparedStatement ps = con.prepareStatement(checkSql)) {

                    ps.setInt(1, transactionId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        bookId = rs.getInt("book_id");
                        issueDate = rs.getDate("issue_date");
                    }
                }

                // Calculate fine
                java.time.LocalDate issueLocalDate =
                        issueDate.toLocalDate();

                java.time.LocalDate today =
                        java.time.LocalDate.now();

                long totalDays =
                        java.time.temporal.ChronoUnit.DAYS.between(
                                issueLocalDate, today);

                long daysLate = Math.max(0, totalDays - 15);

                double fineAmount = daysLate * 10.0;

                // Update transaction
                try (PreparedStatement ps = con.prepareStatement(returnSql)) {

                    ps.setDouble(1, fineAmount);
                    ps.setInt(2, transactionId);

                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return false;
                    }
                }

                // Increase book quantity
                try (PreparedStatement ps = con.prepareStatement(quantitySql)) {

                    ps.setInt(1, bookId);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("Book not found.");
                    }
                }

                con.commit();
                return true;

            } catch (SQLException e) {

                con.rollback();
                throw e;
            }
        }
    }
    @Override
    public List<TransactionRecord> getAllTransactions()
            throws SQLException {

        List<TransactionRecord> records = new ArrayList<>();

        String sql = "SELECT t.transaction_id, s.name, s.roll_number, "
                + "b.title, t.issue_date, t.return_date, t.status "
                + "FROM transactions t "
                + "JOIN students s ON t.student_id = s.student_id "
                + "JOIN books b ON t.book_id = b.book_id "
                + "ORDER BY t.transaction_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                TransactionRecord record = new TransactionRecord(
                        rs.getInt("transaction_id"),
                        rs.getString("name"),
                        rs.getString("roll_number"),
                        rs.getString("title"),
                        rs.getDate("issue_date"),
                        rs.getDate("return_date"),
                        rs.getString("status")
                );

                records.add(record);
            }
        }

        return records;
    }
}
