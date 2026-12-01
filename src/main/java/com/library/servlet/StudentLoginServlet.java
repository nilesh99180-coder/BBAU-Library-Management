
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

@WebServlet("/StudentLoginServlet")
public class StudentLoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String rollNumber = request.getParameter("roll_number");
        String password = request.getParameter("password");

        try {
            StudentDAO studentDAO = new StudentDAO();

            Student student =
                    studentDAO.getStudentByRollNumber(rollNumber);

            if (student != null &&
                    PasswordUtil.verifyPassword(
                            password,
                            studentDAO.getPasswordHashByRollNumber(rollNumber))) {

                HttpSession session = request.getSession();

                session.setAttribute("studentId", student.getId());
                session.setAttribute("studentName", student.getName());
                session.setAttribute("studentRole", student.getRole());

                response.sendRedirect("student-dashboard.html");

            } else {
                response.sendRedirect(
                        request.getContextPath()
                        + "/login.html?role=student&error=1");
            }

        } catch (Exception e) {
            throw new ServletException("Student login failed.", e);
        }
    }
}
