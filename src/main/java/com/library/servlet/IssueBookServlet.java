
package com.library.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

import com.library.dao.TransactionDAO;
import com.library.model.Book;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/IssueBookServlet")
public class IssueBookServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private TransactionDAO transactionDAO = new TransactionDAO();

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("studentId") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login.html?role=student");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {

            List<Book> books = transactionDAO.getAvailableBooks();

            out.println("<!DOCTYPE html><html><head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>Issue Book | BBAU Library</title>");
            out.println("<style>");
            out.println("body{font-family:Arial;background:#f2f6fc;padding:25px;color:#173f73}");
            out.println(".box{max-width:1000px;margin:auto;background:white;padding:25px;border-radius:12px}");
            out.println("table{width:100%;border-collapse:collapse;margin-top:20px}");
            out.println("th,td{padding:12px;border:1px solid #ddd;text-align:left}");
            out.println("th{background:#173f73;color:white}");
            out.println("button{background:#16834a;color:white;border:0;padding:9px 15px;border-radius:5px;cursor:pointer}");
            out.println("</style></head><body>");

            out.println("<div class='box'>");
            out.println("<h1>Issue a Book</h1>");
            out.println("<p>Select an available book to issue.</p>");

            out.println("<table>");
            out.println("<tr><th>ID</th><th>Title</th>"
                    + "<th>Author</th><th>Category</th>"
                    + "<th>Available</th><th>Action</th></tr>");

            if (books.isEmpty()) {

                out.println("<tr><td colspan='6'>"
                        + "No books currently available.</td></tr>");

            } else {

                for (Book book : books) {

                    out.println("<tr>");

                    out.println("<td>" + book.getBookId() + "</td>");
                    out.println("<td>" + escapeHtml(book.getTitle()) + "</td>");
                    out.println("<td>" + escapeHtml(book.getAuthor()) + "</td>");
                    out.println("<td>" + escapeHtml(book.getCategory()) + "</td>");
                    out.println("<td>" + book.getQuantity() + "</td>");

                    out.println("<td><form method='post' action='IssueBookServlet'>");
                    out.println("<input type='hidden' name='book_id' value='"
                            + book.getBookId() + "'>");
                    out.println("<button type='submit'>Issue Book</button>");
                    out.println("</form></td>");

                    out.println("</tr>");
                }
            }

            out.println("</table>");
            out.println("<p><a href='student-dashboard.html'>Back to Dashboard</a></p>");
            out.println("</div></body></html>");

        } catch (SQLException e) {
            throw new ServletException("Unable to load available books.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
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

        try (PrintWriter out = response.getWriter()) {

            try {

                int studentId = Integer.parseInt(studentIdValue.toString());

                int bookId = Integer.parseInt(
                        request.getParameter("book_id"));

                boolean issued = transactionDAO.issueBook(bookId, studentId);

                if (issued) {

                    out.println("<h2>Book issued successfully!</h2>");
                    out.println("<a href='SearchBooksServlet'>"
                            + "Back to Books</a>");

                } else {

                    out.println("<h3>Book not available.</h3>");
                }

            } catch (NumberFormatException e) {

                out.println("<h3>Invalid book ID.</h3>");

            } catch (SQLException e) {

                out.println("<h3>Issue failed. Please check the "
                        + "server console.</h3>");

                e.printStackTrace();
            }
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
