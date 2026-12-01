
package com.library.servlet;

import java.io.IOException;

import com.library.dao.BookDAO;
import com.library.model.Book;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/AddBookServlet")
public class AddBookServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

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

        String title = request.getParameter("title");
        String author = request.getParameter("author");
        String category = request.getParameter("category");
        String quantityText = request.getParameter("quantity");

        try {
            int quantity = Integer.parseInt(quantityText);

            if (title == null || title.trim().isEmpty()
                    || author == null || author.trim().isEmpty()
                    || category == null || category.trim().isEmpty()
                    || quantity < 1) {

                response.sendRedirect("add-book.html?error=1");
                return;
            }

            Book book = new Book(
                    0,
                    title.trim(),
                    author.trim(),
                    category.trim(),
                    quantity
            );

            BookDAO bookDAO = new BookDAO();

            boolean added = bookDAO.addBook(book);

            if (added) {
                response.sendRedirect("ManageBooksServlet?added=1");
            } else {
                response.sendRedirect("add-book.html?error=1");
            }

        } catch (NumberFormatException e) {
            response.sendRedirect("add-book.html?error=1");

        } catch (Exception e) {
            throw new ServletException("Unable to add book.", e);
        }
    }
}
