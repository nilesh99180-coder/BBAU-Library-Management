package com.library.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import com.library.dao.StudentDAO;
import com.library.model.Student;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/ManageStudentsServlet")
public class ManageStudentsServlet extends HttpServlet {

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
            StudentDAO studentDAO = new StudentDAO();
            List<Student> students = studentDAO.getAllStudents();

            PrintWriter out = response.getWriter();

            out.println("<!DOCTYPE html><html><head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>Manage Students</title>");

            out.println("<style>");
            out.println("body{font-family:Arial;background:#f2f6fc;padding:25px}");
            out.println(".box{max-width:1100px;margin:auto;background:white;padding:25px;border-radius:10px}");
            out.println("h1{color:#174ea6}");
            out.println("table{width:100%;border-collapse:collapse;margin-top:20px}");
            out.println("th,td{padding:12px;border:1px solid #ddd;text-align:left}");
            out.println("th{background:#174ea6;color:white}");
            out.println("a{color:#174ea6}");
            out.println("</style></head><body>");

            out.println("<div class='box'>");
            out.println("<h1>Manage Students</h1>");
            out.println("<p>Student records stored in the library database.</p>");

            out.println("<table>");
            out.println("<tr><th>ID</th><th>Name</th>");
            out.println("<th>Roll Number</th><th>Email</th>");
            out.println("<th>Phone</th></tr>");

            if (students.isEmpty()) {
                out.println("<tr><td colspan='5'>No students found.</td></tr>");
            }

            for (Student student : students) {

                out.println("<tr>");
                out.println("<td>" + student.getId() + "</td>");
                out.println("<td>" + escapeHtml(student.getName()) + "</td>");
                out.println("<td>" + escapeHtml(student.getRollNumber()) + "</td>");
                out.println("<td>" + escapeHtml(student.getEmail()) + "</td>");
                out.println("<td>" + escapeHtml(student.getPhone()) + "</td>");
                out.println("</tr>");
            }

            out.println("</table>");
            out.println("<p><a href='librarian-dashboard.html'>Back to Dashboard</a></p>");
            out.println("</div></body></html>");

        } catch (Exception e) {
            throw new ServletException("Unable to load students.", e);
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