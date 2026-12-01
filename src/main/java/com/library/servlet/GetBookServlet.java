
package com.library.servlet;

import java.io.IOException;
import java.io.PrintWriter;

import com.library.dao.BookDAO;
import com.library.model.Book;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/GetBookServlet")
public class GetBookServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		HttpSession session = request.getSession(false);

		if (session == null || session.getAttribute("librarianId") == null) {
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
			return;
		}

		response.setContentType("application/json;charset=UTF-8");

		try {
			int bookId = Integer.parseInt(request.getParameter("id"));

			BookDAO bookDAO = new BookDAO();
			Book book = bookDAO.getBookById(bookId);

			try (PrintWriter out = response.getWriter()) {

				if (book != null) {
					out.print("{");
					out.print("\"book_id\":" + book.getBookId() + ",");
					out.print("\"title\":\"" + escapeJson(book.getTitle()) + "\",");
					out.print("\"author\":\"" + escapeJson(book.getAuthor()) + "\",");
					out.print("\"category\":\"" + escapeJson(book.getCategory()) + "\",");
					out.print("\"quantity\":" + book.getQuantity());
					out.print("}");
				} else {
					response.setStatus(HttpServletResponse.SC_NOT_FOUND);
					out.print("{\"error\":\"Book not found\"}");
				}
			}

		} catch (NumberFormatException e) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST);
		} catch (Exception e) {
			getServletContext().log("Unable to fetch book", e);
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
		}
	}

	private String escapeJson(String value) {
		if (value == null)
			return "";

		return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r").replace("\t",
				"\\t");
	}
}
