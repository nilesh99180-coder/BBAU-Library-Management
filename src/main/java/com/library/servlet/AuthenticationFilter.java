package com.library.servlet;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebFilter(urlPatterns = {
        "/student-dashboard.html",
        "/librarian-dashboard.html"
})
public class AuthenticationFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        // Prevent browser from caching dashboard pages
        res.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        res.setDateHeader("Expires", 0);

        HttpSession session = req.getSession(false);

        String path = req.getServletPath();

        if (path.equals("/student-dashboard.html")) {

            if (session == null ||
                    session.getAttribute("studentId") == null) {

                res.sendRedirect(
                        req.getContextPath() + "/login.html?role=student");
                return;
            }

        } else if (path.equals("/librarian-dashboard.html")) {

            if (session == null ||
                    session.getAttribute("librarianId") == null) {

                res.sendRedirect(
                        req.getContextPath() + "/login.html?role=librarian");
                return;
            }
        }

        chain.doFilter(request, response);
    }
}
