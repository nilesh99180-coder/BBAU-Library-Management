
package com.library.servlet;

import java.io.IOException;
import java.util.List;

import com.library.dao.BookDAO;
import com.library.model.Book;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/SearchBooksServlet")
public class SearchBooksServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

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

        String search = request.getParameter("search");

        if (search == null) {
            search = "";
        }

        try {
            BookDAO bookDAO = new BookDAO();
            List<Book> books = bookDAO.searchBooks(search);

            var out = response.getWriter();

            out.println("<!DOCTYPE html><html><head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1'>");
            out.println("<title>Search Books</title>");
            out.println("<style>");
            out.println("body{font-family:Arial;background:#f2f6fc;margin:0;padding:25px;color:#173f73}");
            out.println(".box{max-width:1000px;margin:auto;background:white;padding:24px;border-radius:12px}");
            out.println("input,button{padding:11px;border-radius:5px;border:1px solid #ccc}");
            out.println("button{background:#173f73;color:white;cursor:pointer}");
            out.println("table{width:100%;border-collapse:collapse;margin-top:20px}");
            out.println("th,td{padding:12px;border:1px solid #ddd;text-align:left}");
            out.println("th{background:#173f73;color:white}");
            out.println("</style></head><body><div class='box'>");

            out.println("<h1>Search Library Books</h1>");
            out.println("<form method='get' action='SearchBooksServlet'>");
            out.println("<input name='search' placeholder='Book title, author or category' value='"
                    + escapeHtml(search) + "'>");
            out.println("<button type='submit'>Search</button></form>");

            out.println("<table><tr><th>ID</th><th>Title</th><th>Author</th><th>Category</th><th>Quantity</th></tr>");

            for (Book book : books) {

                out.println("<tr><td>" + book.getBookId() + "</td>");
                out.println("<td>" + escapeHtml(book.getTitle()) + "</td>");
                out.println("<td>" + escapeHtml(book.getAuthor()) + "</td>");
                out.println("<td>" + escapeHtml(book.getCategory()) + "</td>");
                out.println("<td>" + book.getQuantity() + "</td></tr>");
            }

            out.println("</table>");

            if (books.isEmpty()) {
                out.println("<p>No books found. Try another search.</p>");
            }

            out.println("<p><a href='student-dashboard.html'>Back to Dashboard</a></p>");
            out.println("</div></body></html>");

        } catch (Exception e) {
            getServletContext().log("Unable to search books.", e);
            throw new ServletException("Unable to search books.", e);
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
