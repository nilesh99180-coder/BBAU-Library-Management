
package com.library.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;

import com.library.dao.TransactionDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/ReturnBookServlet")
public class ReturnBookServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private TransactionDAO transactionDAO = new TransactionDAO();

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        Object idValue = session == null
                ? null : session.getAttribute("studentId");

        if (idValue == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login.html?role=student");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {

            try {

                int studentId = Integer.parseInt(idValue.toString());

                int transactionId = Integer.parseInt(
                        request.getParameter("transaction_id"));

                boolean returned = transactionDAO.returnBook(
                        transactionId, studentId);

                if (returned) {

                    response.sendRedirect(
                            "MyIssuedBooksServlet?returned=1");

                } else {

                    out.println("<h3>Active issued book not found.</h3>");
                }

            } catch (NumberFormatException e) {

                out.println("<h3>Invalid transaction ID.</h3>");

            } catch (SQLException e) {

                out.println("<h3>Return failed. Check the server console.</h3>");
                e.printStackTrace();
            }
        }
    }
}
