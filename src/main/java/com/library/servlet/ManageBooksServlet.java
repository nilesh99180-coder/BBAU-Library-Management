
package com.library.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import com.library.dao.BookDAO;
import com.library.model.Book;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/ManageBooksServlet")
public class ManageBooksServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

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

        try {
            BookDAO bookDAO = new BookDAO();
            List<Book> books = bookDAO.getAllBooks();

            try (PrintWriter out = response.getWriter()) {

                out.println("<!DOCTYPE html><html><head>");
                out.println("<meta charset='UTF-8'>");
                out.println("<meta name='viewport' content='width=device-width, initial-scale=1'>");
                out.println("<title>Manage Books | BBAU Library</title>");
                out.println("<link rel='stylesheet' href='style.css'>");

                out.println("<style>");
                out.println("body{background:#f4f7fc;color:#15233b}");
                out.println(".container{max-width:1200px;margin:35px auto;padding:20px}");
                out.println("h1{color:#102a56;font-family:Georgia,serif}");
                out.println(".table-wrap{overflow-x:auto;background:white;padding:18px;border-radius:10px;box-shadow:0 5px 22px #19375f12}");
                out.println("table{width:100%;border-collapse:collapse;min-width:750px}");
                out.println("th,td{padding:14px;text-align:left;border-bottom:1px solid #e5ebf4;font-size:13px}");
                out.println("th{background:#102a56;color:white}");
                out.println("tr:hover td{background:#f5f8fc}");
                out.println(".back{display:inline-block;margin-bottom:20px;color:#1c5eb8;font-weight:bold}");
                out.println(".edit-btn{background:#174ea6;color:white;padding:8px 14px;text-decoration:none;border-radius:5px}");
                out.println(".delete-btn{background:#dc3545;color:white;padding:8px 14px;border:0;border-radius:5px;cursor:pointer}");
                out.println(".add-btn{display:inline-block;background:#16834a;color:white;padding:10px 18px;text-decoration:none;border-radius:6px;margin:12px 0 20px}");
                out.println("</style></head><body><div class='container'>");

                out.println("<a class='back' href='librarian-dashboard.html'>&larr; Back to Dashboard</a>");
                out.println("<h1>Manage Books</h1>");
                out.println("<p>Books currently stored in the library database.</p>");
                out.println("<a class='add-btn' href='add-book.html'>+ Add New Book</a>");

                out.println("<div class='table-wrap'><table>");
                out.println("<tr><th>ID</th><th>Title</th><th>Author</th><th>Category</th><th>Quantity</th><th>Action</th></tr>");

                int count = 0;

                for (Book book : books) {

                    count++;

                    int id = book.getBookId();

                    out.println("<tr>");
                    out.println("<td>" + id + "</td>");
                    out.println("<td>" + escapeHtml(book.getTitle()) + "</td>");
                    out.println("<td>" + escapeHtml(book.getAuthor()) + "</td>");
                    out.println("<td>" + escapeHtml(book.getCategory()) + "</td>");
                    out.println("<td>" + book.getQuantity() + "</td>");

                    out.println("<td>");

                    out.println("<a class='edit-btn' href='edit-book.html?id="
                            + id + "'>Edit</a> ");

                    out.println("<form action='DeleteBookServlet' method='post' "
                            + "style='display:inline;' "
                            + "onsubmit=\"return confirm('Are you sure you want to delete this book?');\">");

                    out.println("<input type='hidden' name='book_id' value='"
                            + id + "'>");

                    out.println("<button type='submit' class='delete-btn'>Delete</button>");

                    out.println("</form>");

                    out.println("</td>");
                    out.println("</tr>");
                }

                if (count == 0) {
                    out.println("<tr><td colspan='6'>No books found.</td></tr>");
                }

                out.println("</table></div></div></body></html>");
            }

        } catch (Exception e) {
            getServletContext().log("Unable to load books", e);
            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Books could not be loaded. Check the server log.");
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
