
package com.library.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.library.interfaces.ReportOperations;
import com.library.model.OverdueBook;
import com.library.util.DBConnection;

public class ReportDAO implements ReportOperations {

    @Override
    public List<OverdueBook> getOverdueBooks()
            throws SQLException {

        List<OverdueBook> records = new ArrayList<>();

        String sql = "SELECT t.transaction_id, s.name, s.roll_number, "
                + "b.title, t.issue_date, "
                + "(DATEDIFF(CURRENT_DATE, t.issue_date) - 15) AS overdue_days "
                + "FROM transactions t "
                + "JOIN students s ON t.student_id = s.student_id "
                + "JOIN books b ON t.book_id = b.book_id "
                + "WHERE t.status = 'Issued' "
                + "AND DATEDIFF(CURRENT_DATE, t.issue_date) > 15 "
                + "ORDER BY t.issue_date ASC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                OverdueBook book = new OverdueBook(
                        rs.getInt("transaction_id"),
                        rs.getString("name"),
                        rs.getString("roll_number"),
                        rs.getString("title"),
                        rs.getDate("issue_date"),
                        rs.getInt("overdue_days")
                );

                records.add(book);
            }
        }

        return records;
    }
}
