package com.library.servlet;

import java.io.IOException;

import com.library.dao.BookDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/DeleteBookServlet")
public class DeleteBookServlet extends HttpServlet {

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

            BookDAO bookDAO = new BookDAO();

            boolean deleted = bookDAO.deleteBook(bookId);

            if (deleted) {
                response.sendRedirect("ManageBooksServlet?deleted=1");
            } else {
                response.sendRedirect("ManageBooksServlet?error=issued");
            }

        } catch (NumberFormatException e) {
            response.sendRedirect("ManageBooksServlet?error=1");

        } catch (Exception e) {
            throw new ServletException("Unable to delete book.", e);
        }
    }
}