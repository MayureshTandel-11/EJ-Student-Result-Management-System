package com.college.srms.servlet;

import com.college.srms.dao.SubjectDAO;
import com.college.srms.model.Subject;
import com.college.srms.util.ServletHtmlHelper;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

@WebServlet(name = "ViewSubjectServlet", urlPatterns = {"/ViewSubjectServlet"})
public class ViewSubjectServlet extends HttpServlet {

    private final SubjectDAO subjectDAO = new SubjectDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("adminLoggedIn") == null) {
            response.sendRedirect("adminLogin.html");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        try {
            List<Subject> subjects = subjectDAO.getAllSubjects();
            String message = (String) request.getAttribute("message");

            ServletHtmlHelper.printPageStart(out, "Subject List");
            out.println("<h1>Subject List</h1>");
            ServletHtmlHelper.printMessage(out, message, true);
            out.println("<p><a href='addSubject.html'>Add Subject</a> | <a href='AdminDashboardServlet'>Dashboard</a></p>");
            out.println("<table>");
            out.println("<tr><th>ID</th><th>Code</th><th>Name</th><th>Max Marks</th><th>Actions</th></tr>");

            for (Subject sub : subjects) {
                out.println("<tr>");
                out.println("<td>" + sub.getSubjectId() + "</td>");
                out.println("<td>" + ServletHtmlHelper.escape(sub.getSubjectCode()) + "</td>");
                out.println("<td>" + ServletHtmlHelper.escape(sub.getSubjectName()) + "</td>");
                out.println("<td>" + sub.getMaxMarks() + "</td>");
                out.println("<td><a href='EditSubjectServlet?id=" + sub.getSubjectId() + "'>Edit</a> | ");
                out.println("<a href='DeleteSubjectServlet?id=" + sub.getSubjectId() + "' onclick=\"return confirm('Delete this subject?');\">Delete</a></td>");
                out.println("</tr>");
            }

            if (subjects.isEmpty()) {
                out.println("<tr><td colspan='5'>No subjects found. Add subjects using the application.</td></tr>");
            }

            out.println("</table>");
            ServletHtmlHelper.printPageEnd(out);
        } catch (SQLException e) {
            e.printStackTrace();
            out.println("<html><body><h3>Database connection failed.</h3></body></html>");
        }
    }
}
