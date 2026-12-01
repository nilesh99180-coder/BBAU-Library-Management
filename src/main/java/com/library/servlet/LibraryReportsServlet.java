
package com.library.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

import com.library.dao.ReportDAO;
import com.library.model.OverdueBook;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/LibraryReportsServlet")
public class LibraryReportsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private ReportDAO reportDAO = new ReportDAO();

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

            List<OverdueBook> records =
                    reportDAO.getOverdueBooks();

            double totalFine = 0;
            int count = 0;

            out.println("<!DOCTYPE html><html><head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>Library Reports</title>");

            out.println("<style>");
            out.println("body{font-family:Arial;background:#f3f6fb;padding:25px;}");
            out.println(".box{background:white;padding:25px;border-radius:10px;max-width:1100px;margin:auto;}");
            out.println("h1{color:#173b70;text-align:center;}");
            out.println("table{width:100%;border-collapse:collapse;margin-top:20px;}");
            out.println("th,td{border:1px solid #ddd;padding:12px;text-align:left;}");
            out.println("th{background:#173b70;color:white;}");
            out.println(".back{display:inline-block;margin-top:20px;background:#173b70;color:white;padding:10px 15px;text-decoration:none;border-radius:5px;}");
            out.println("</style></head><body>");

            out.println("<div class='box'>");

            out.println("<h1>Reports & Overdue Books</h1>");
            out.println("<p>Loan period: 15 days | Late fine: Rs. 10 per day</p>");

            out.println("<table>");

            out.println("<tr><th>Transaction ID</th><th>Student</th>");
            out.println("<th>Roll Number</th><th>Book</th>");
            out.println("<th>Issue Date</th><th>Overdue Days</th>");
            out.println("<th>Estimated Fine</th></tr>");

            if (records.isEmpty()) {

                out.println("<tr><td colspan='7'>"
                        + "No overdue books found.</td></tr>");

            } else {

                for (OverdueBook book : records) {

                    double fine = book.getEstimatedFine();

                    totalFine += fine;
                    count++;

                    out.println("<tr>");

                    out.println("<td>" + book.getTransactionId() + "</td>");
                    out.println("<td>" + escapeHtml(book.getStudentName()) + "</td>");
                    out.println("<td>" + escapeHtml(book.getRollNumber()) + "</td>");
                    out.println("<td>" + escapeHtml(book.getBookTitle()) + "</td>");
                    out.println("<td>" + book.getIssueDate() + "</td>");
                    out.println("<td>" + book.getOverdueDays() + "</td>");
                    out.println("<td>Rs. " + fine + "</td>");

                    out.println("</tr>");
                }
            }

            out.println("</table>");

            out.println("<h3>Total Overdue Books: " + count + "</h3>");
            out.println("<h3>Total Estimated Fine: Rs. " + totalFine + "</h3>");

            out.println("<a class='back' href='librarian-dashboard.html'>"
                    + "Back to Dashboard</a>");

            out.println("</div></body></html>");

        } catch (SQLException e) {

            throw new ServletException(
                    "Error loading library reports.", e);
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
