
package com.library.servlet;

import java.io.IOException;
import java.sql.SQLException;

import com.library.dao.TransactionDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/LibrarianReturnBookServlet")
public class LibrarianReturnBookServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private TransactionDAO transactionDAO = new TransactionDAO();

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

            boolean returned =
                    transactionDAO.librarianReturnBook(transactionId);

            if (returned) {

                response.sendRedirect("IssueReturnServlet");

            } else {

                response.setContentType("text/html;charset=UTF-8");
                response.getWriter().println(
                        "<h3>Active issued book not found.</h3>");
            }

        } catch (NumberFormatException e) {

            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().println(
                    "<h3>Invalid transaction ID.</h3>");

        } catch (SQLException e) {

            throw new ServletException("Librarian return failed.", e);
        }
    }
}
