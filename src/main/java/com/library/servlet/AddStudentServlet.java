
package com.library.servlet;

import java.io.IOException;

import com.library.dao.StudentDAO;
import com.library.model.Student;
import com.library.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/AddStudentServlet")
public class AddStudentServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private StudentDAO studentDAO = new StudentDAO();

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("librarianId") == null) {

            response.sendRedirect("login.html");
            return;
        }

        String name = request.getParameter("name");
        String rollNumber = request.getParameter("roll_number");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String password = request.getParameter("password");

        if (name == null || name.trim().isEmpty()
                || rollNumber == null || rollNumber.trim().isEmpty()
                || password == null || password.isEmpty()) {

            response.getWriter().println(
                    "Name, Roll Number and Password are required.");
            return;
        }

        try {

            String hashedPassword =
                    PasswordUtil.hashPassword(password);

            Student student = new Student(
                    0,
                    name.trim(),
                    email,
                    rollNumber.trim(),
                    phone
            );

            boolean added = studentDAO.addStudent(
                    student, hashedPassword);

            response.setContentType("text/html;charset=UTF-8");

            if (added) {

                response.getWriter().println(
                        "<h2>Student Added Successfully!</h2>"
                        + "<a href='librarian-dashboard.html'>"
                        + "Back to Dashboard</a>"
                );

            } else {

                response.getWriter().println(
                        "<h3>Unable to add student.</h3>");
            }

        } catch (Exception e) {

            throw new ServletException(
                    "Unable to add student.", e);
        }
    }
}
