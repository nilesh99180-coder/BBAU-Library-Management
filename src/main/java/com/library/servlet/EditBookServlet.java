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

@WebServlet("/EditBookServlet")
public class EditBookServlet extends HttpServlet {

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

        try {
            int bookId = Integer.parseInt(
                    request.getParameter("book_id"));

            String title = request.getParameter("title");
            String author = request.getParameter("author");
            String category = request.getParameter("category");
            int quantity = Integer.parseInt(
                    request.getParameter("quantity"));

            if (title == null || title.trim().isEmpty()
                    || author == null || author.trim().isEmpty()
                    || category == null || category.trim().isEmpty()
                    || quantity < 0) {

                response.sendRedirect("ManageBooksServlet?error=1");
                return;
            }

            Book book = new Book(
                    bookId,
                    title.trim(),
                    author.trim(),
                    category.trim(),
                    quantity
            );

            BookDAO bookDAO = new BookDAO();

            boolean updated = bookDAO.updateBook(book);

            if (updated) {
                response.sendRedirect("ManageBooksServlet?updated=1");
            } else {
                response.sendRedirect("ManageBooksServlet?error=1");
            }

        } catch (NumberFormatException e) {
            response.sendRedirect("ManageBooksServlet?error=1");

        } catch (Exception e) {
            throw new ServletException("Unable to update book.", e);
        }
    }
}