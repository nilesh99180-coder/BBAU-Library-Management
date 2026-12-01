
package com.library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.library.interfaces.FineOperations;
import com.library.model.FineRecord;
import com.library.model.FineSummary;
import com.library.util.DBConnection;

public class FineDAO implements FineOperations {

    @Override
    public FineSummary getFineSummary() throws SQLException {

        String sql = "SELECT "
                + "COUNT(*) AS total_transactions, "
                + "SUM(CASE WHEN status = 'Issued' THEN 1 ELSE 0 END) AS issued_books, "
                + "SUM(CASE WHEN status = 'Returned' THEN 1 ELSE 0 END) AS returned_books, "
                + "COALESCE(SUM(CASE WHEN fine_paid = 0 THEN fine_amount ELSE 0 END), 0) AS pending_fine, "
                + "COALESCE(SUM(CASE WHEN fine_paid = 1 THEN fine_amount ELSE 0 END), 0) AS collected_fine "
                + "FROM transactions";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                return new FineSummary(
                        rs.getInt("total_transactions"),
                        rs.getInt("issued_books"),
                        rs.getInt("returned_books"),
                        rs.getDouble("pending_fine"),
                        rs.getDouble("collected_fine")
                );
            }
        }

        return new FineSummary(0, 0, 0, 0, 0);
    }

    @Override
    public List<FineRecord> getAllFineRecords()
            throws SQLException {

        List<FineRecord> records = new ArrayList<>();

        String sql = "SELECT t.transaction_id, s.name, s.roll_number, "
                + "b.title, t.fine_amount, t.fine_paid, "
                + "t.fine_paid_date "
                + "FROM transactions t "
                + "JOIN students s ON t.student_id = s.student_id "
                + "JOIN books b ON t.book_id = b.book_id "
                + "WHERE t.fine_amount > 0 "
                + "ORDER BY t.transaction_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                FineRecord record = new FineRecord(
                        rs.getInt("transaction_id"),
                        rs.getString("name"),
                        rs.getString("roll_number"),
                        rs.getString("title"),
                        rs.getDouble("fine_amount"),
                        rs.getBoolean("fine_paid"),
                        rs.getDate("fine_paid_date")
                );

                records.add(record);
            }
        }

        return records;
    }

    @Override
    public boolean collectFine(int transactionId)
            throws SQLException {

        String sql = "UPDATE transactions "
                + "SET fine_paid = 1, fine_paid_date = CURRENT_DATE "
                + "WHERE transaction_id = ? "
                + "AND fine_paid = 0 AND fine_amount > 0 "
                + "AND status = 'Returned'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, transactionId);

            return ps.executeUpdate() > 0;
        }
    }
}
