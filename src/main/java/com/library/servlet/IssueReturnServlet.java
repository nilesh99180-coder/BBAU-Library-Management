
package com.library.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

import com.library.dao.TransactionDAO;
import com.library.model.TransactionRecord;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/IssueReturnServlet")
public class IssueReturnServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private TransactionDAO transactionDAO = new TransactionDAO();

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("librarianId") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login.html?role=librarian");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {

            List<TransactionRecord> records =
                    transactionDAO.getAllTransactions();

            out.println("<!DOCTYPE html><html><head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>Issue and Return Management</title>");

            out.println("<style>");
            out.println("body{font-family:Arial;background:#f1f5f9;padding:25px;}");
            out.println("table{width:100%;border-collapse:collapse;background:white;}");
            out.println("th,td{padding:12px;border:1px solid #ddd;text-align:left;}");
            out.println("th{background:#173b70;color:white;}");
            out.println("h2{color:#173b70;}");
            out.println("button{background:#16834a;color:white;border:0;padding:8px 12px;border-radius:5px;cursor:pointer;}");
            out.println("</style></head><body>");

            out.println("<h2>Issue & Return Management</h2>");
            out.println("<table>");

            out.println("<tr><th>ID</th><th>Student</th>"
                    + "<th>Roll Number</th><th>Book</th>"
                    + "<th>Issue Date</th><th>Return Date</th>"
                    + "<th>Status</th><th>Action</th></tr>");

            if (records.isEmpty()) {

                out.println("<tr><td colspan='8'>"
                        + "No transaction records found.</td></tr>");

            } else {

                for (TransactionRecord record : records) {

                    out.println("<tr>");

                    out.println("<td>" + record.getTransactionId() + "</td>");
                    out.println("<td>" + escapeHtml(record.getStudentName()) + "</td>");
                    out.println("<td>" + escapeHtml(record.getRollNumber()) + "</td>");
                    out.println("<td>" + escapeHtml(record.getBookTitle()) + "</td>");
                    out.println("<td>" + record.getIssueDate() + "</td>");
                    out.println("<td>" + record.getReturnDate() + "</td>");
                    out.println("<td>" + escapeHtml(record.getStatus()) + "</td>");

                    if ("Issued".equals(record.getStatus())) {

                        out.println("<td>");
                        out.println("<form action='LibrarianReturnBookServlet' method='post'>");

                        out.println("<input type='hidden' name='transaction_id' value='"
                                + record.getTransactionId() + "'>");

                        out.println("<button type='submit'>Return Book</button>");
                        out.println("</form>");
                        out.println("</td>");

                    } else {

                        out.println("<td>Completed</td>");
                    }

                    out.println("</tr>");
                }
            }

            out.println("</table>");
            out.println("<br><a href='librarian-dashboard.html'>Back to Dashboard</a>");
            out.println("</body></html>");

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to load issue and return records.", e);
        }
    }

    private String escapeHtml(String value) {

        if (value == null) return "";

        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
