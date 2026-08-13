package com.college.srms.servlet;

import com.college.srms.dao.StudentDAO;
import com.college.srms.model.Student;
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

@WebServlet(name = "SearchStudentServlet", urlPatterns = {"/SearchStudentServlet"})
public class SearchStudentServlet extends HttpServlet {

    private final StudentDAO studentDAO = new StudentDAO();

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
        String keyword = request.getParameter("keyword");

        try {
            List<Student> students;
            if (keyword == null || keyword.trim().isEmpty()) {
                students = studentDAO.getAllStudents();
            } else {
                students = studentDAO.searchStudents(keyword.trim());
            }

            ServletHtmlHelper.printPageStart(out, "Search Student");
            out.println("<h1>Search Student</h1>");
            out.println("<form method='get' action='SearchStudentServlet'>");
            out.println("<input type='text' name='keyword' value='" + ServletHtmlHelper.escape(keyword) + "' placeholder='Roll number or name'>");
            out.println("<button type='submit' class='btn btn-primary'>Search</button>");
            out.println("<a class='btn btn-secondary' href='searchStudent.html'>New Search</a>");
            out.println("</form>");

            out.println("<h2>Results</h2>");
            out.println("<table>");
            out.println("<tr><th>ID</th><th>Roll No</th><th>Name</th><th>Email</th><th>Course</th><th>Semester</th></tr>");

            for (Student s : students) {
                out.println("<tr>");
                out.println("<td>" + s.getStudentId() + "</td>");
                out.println("<td>" + ServletHtmlHelper.escape(s.getRollNo()) + "</td>");
                out.println("<td>" + ServletHtmlHelper.escape(s.getName()) + "</td>");
                out.println("<td>" + ServletHtmlHelper.escape(s.getEmail()) + "</td>");
                out.println("<td>" + ServletHtmlHelper.escape(s.getCourse()) + "</td>");
                out.println("<td>" + s.getSemester() + "</td>");
                out.println("</tr>");
            }

            if (students.isEmpty()) {
                out.println("<tr><td colspan='6'>No matching students found.</td></tr>");
            }

            out.println("</table>");
            out.println("<p><a href='AdminDashboardServlet'>Back to Dashboard</a></p>");
            ServletHtmlHelper.printPageEnd(out);
        } catch (SQLException e) {
            e.printStackTrace();
            out.println("<html><body><h3>Database connection failed.</h3></body></html>");
        }
    }
}
