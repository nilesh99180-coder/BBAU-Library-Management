
package com.library.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

import com.library.dao.FineDAO;
import com.library.model.FineRecord;
import com.library.model.FineSummary;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/FineCollectionServlet")
public class FineCollectionServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private FineDAO fineDAO = new FineDAO();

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

            FineSummary summary = fineDAO.getFineSummary();

            List<FineRecord> records =
                    fineDAO.getAllFineRecords();

            double pendingTotal = 0;
            double collectedTotal = 0;

            out.println("<!DOCTYPE html><html><head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>Fine Collection</title>");

            out.println("<style>");
            out.println("body{font-family:Arial;background:#f3f6fa;padding:25px;}");
            out.println("table{width:100%;border-collapse:collapse;background:white;}");
            out.println("th,td{padding:12px;border:1px solid #ddd;text-align:center;}");
            out.println("th{background:#173b67;color:white;}");
            out.println("h2{color:#173b67;}");
            out.println("button{background:#16834a;color:white;padding:8px 15px;border:0;cursor:pointer;}");
            out.println("</style></head><body>");

            out.println("<h2>Library Report Dashboard</h2>");

            out.println("<h3>Total Transactions: "
                    + summary.getTotalTransactions() + "</h3>");

            out.println("<h3>Issued Books: "
                    + summary.getIssuedBooks() + "</h3>");

            out.println("<h3>Returned Books: "
                    + summary.getReturnedBooks() + "</h3>");

            out.println("<h3>Pending Fine: Rs. "
                    + summary.getPendingFine() + "</h3>");

            out.println("<h3>Collected Fine: Rs. "
                    + summary.getCollectedFine() + "</h3>");

            out.println("<h2>Library Fine Collection</h2>");

            out.println("<table>");

            out.println("<tr><th>ID</th><th>Student</th>"
                    + "<th>Roll Number</th><th>Book</th>"
                    + "<th>Fine</th><th>Status</th>"
                    + "<th>Payment Date</th><th>Action</th></tr>");

            if (records.isEmpty()) {

                out.println("<tr><td colspan='8'>"
                        + "No fine records found.</td></tr>");

            } else {

                for (FineRecord record : records) {

                    int transactionId = record.getTransactionId();
                    double fine = record.getFineAmount();
                    boolean paid = record.isFinePaid();

                    if (paid) {
                        collectedTotal += fine;
                    } else {
                        pendingTotal += fine;
                    }

                    out.println("<tr>");

                    out.println("<td>" + transactionId + "</td>");

                    out.println("<td>"
                            + escapeHtml(record.getStudentName()) + "</td>");

                    out.println("<td>"
                            + escapeHtml(record.getRollNumber()) + "</td>");

                    out.println("<td>"
                            + escapeHtml(record.getBookTitle()) + "</td>");

                    out.println("<td>Rs. " + fine + "</td>");

                    out.println(paid
                            ? "<td>Paid</td>"
                            : "<td>Pending</td>");

                    out.println("<td>" + record.getPaymentDate() + "</td>");

                    if (!paid) {

                        out.println("<td>");
                        out.println("<form method='post' action='FineCollectionServlet'>");

                        out.println("<input type='hidden' name='transaction_id' value='"
                                + transactionId + "'>");

                        out.println("<button type='submit'>Collect Fine</button>");
                        out.println("</form>");
                        out.println("</td>");

                    } else {

                        out.println("<td>Completed</td>");
                    }

                    out.println("</tr>");
                }
            }

            out.println("</table>");

            out.println("<h3>Pending Fine: Rs. " + pendingTotal + "</h3>");
            out.println("<h3>Collected Fine: Rs. " + collectedTotal + "</h3>");

            out.println("<br><a href='librarian-dashboard.html'>Back to Dashboard</a>");

            out.println("</body></html>");

        } catch (SQLException e) {

            throw new ServletException("Fine collection failed.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("librarianId") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login.html?role=librarian");
            return;
        }

        try {

            int transactionId = Integer.parseInt(
                    request.getParameter("transaction_id"));

            fineDAO.collectFine(transactionId);

            response.sendRedirect(
                    request.getContextPath() + "/FineCollectionServlet");

        } catch (NumberFormatException e) {

            throw new ServletException("Invalid transaction ID.", e);

        } catch (SQLException e) {

            throw new ServletException("Fine payment update failed.", e);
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
