
package com.library.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

import com.library.dao.TransactionDAO;
import com.library.model.IssuedBook;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/MyIssuedBooksServlet")
public class MyIssuedBooksServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private TransactionDAO transactionDAO = new TransactionDAO();

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        Object studentIdValue = session == null
                ? null : session.getAttribute("studentId");

        if (studentIdValue == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login.html?role=student");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");

        int studentId = Integer.parseInt(studentIdValue.toString());

        String view = request.getParameter("view");

        if (view == null) {
            view = "issued";
        }

        try (PrintWriter out = response.getWriter()) {

            List<IssuedBook> books =
                    transactionDAO.getMyIssuedBooks(studentId, view);

            out.println("<!DOCTYPE html><html><head><title>My Issued Books</title>");
            out.println("<meta charset='UTF-8'>");
            out.println("<style>");
            out.println("body{font-family:Arial;background:#f0f5ff;padding:25px}");
            out.println("h2{color:#174ea6}");
            out.println("table{border-collapse:collapse;width:100%;background:white}");
            out.println("th,td{border:1px solid #ddd;padding:10px;text-align:left}");
            out.println("th{background:#174ea6;color:white}");
            out.println("</style></head><body>");

            if ("return".equals(view)) {
                out.println("<h2>Return Book</h2>");
            } else if ("fine".equals(view)) {
                out.println("<h2>Return Date & Fine Details</h2>");
            } else {
                out.println("<h2>My Issued Books</h2>");
            }

            out.println("<table><tr><th>Transaction ID</th><th>Book</th>");
            out.println("<th>Author</th><th>Issue Date</th>");
            out.println("<th>Due Date</th><th>Return Date</th>");
            out.println("<th>Status</th><th>Late Fine</th>");

            if ("return".equals(view)) {
                out.println("<th>Action</th>");
            }

            out.println("</tr>");

            if (books.isEmpty()) {

                out.println("<tr><td colspan='9'>"
                        + "No issued books found.</td></tr>");

            } else {

                for (IssuedBook book : books) {

                    out.println("<tr><td>" + book.getTransactionId()
                            + "</td><td>" + escapeHtml(book.getTitle())
                            + "</td><td>" + escapeHtml(book.getAuthor())
                            + "</td><td>" + book.getIssueDate()
                            + "</td><td>" + book.getDueDate()
                            + "</td><td>" + book.getReturnDate()
                            + "</td><td>" + escapeHtml(book.getStatus())
                            + "</td><td>₹" + book.getFine() + "</td>");

                    if ("return".equals(view)) {

                        out.println("<td>");

                        if ("Issued".equalsIgnoreCase(book.getStatus())) {

                            out.println("<form action='ReturnBookServlet' method='post'>"
                                    + "<input type='hidden' name='transaction_id' value='"
                                    + book.getTransactionId() + "'>"
                                    + "<button type='submit'>Return Book</button>"
                                    + "</form>");
                        }

                        out.println("</td>");
                    }

                    out.println("</tr>");
                }
            }

            out.println("</table>");
            out.println("<p><a href='student-dashboard.html'>Back to Dashboard</a></p>");
            out.println("</body></html>");

        } catch (SQLException e) {

            throw new ServletException("Unable to load issued books.", e);
        }
    }

    private String escapeHtml(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
