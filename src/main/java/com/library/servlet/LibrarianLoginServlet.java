
package com.library.servlet;

import java.io.IOException;

import com.library.dao.LibrarianDAO;
import com.library.model.Librarian;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/LibrarianLoginServlet")
public class LibrarianLoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        try {
            LibrarianDAO librarianDAO = new LibrarianDAO();

            Librarian librarian =
                    librarianDAO.authenticate(username, password);

            if (librarian != null) {

                HttpSession session = request.getSession();

                session.setAttribute("librarianId", librarian.getId());
                session.setAttribute("librarianName", librarian.getName());
                session.setAttribute("librarianRole", librarian.getRole());

                response.sendRedirect("librarian-dashboard.html");

            } else {
                response.sendRedirect(
                        request.getContextPath()
                        + "/login.html?role=librarian&error=1");
            }

        } catch (Exception e) {
            getServletContext().log("Librarian login failed.", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Login could not be completed. Please try again.");
        }
    }
}
