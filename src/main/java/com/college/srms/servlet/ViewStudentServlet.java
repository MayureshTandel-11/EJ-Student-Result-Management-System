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

@WebServlet(name = "ViewStudentServlet", urlPatterns = {"/ViewStudentServlet"})
public class ViewStudentServlet extends HttpServlet {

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

        try {
            List<Student> students = studentDAO.getAllStudents();
            String message = (String) request.getAttribute("message");

            ServletHtmlHelper.printPageStart(out, "Student List");
            out.println("<h1>Student List</h1>");
            ServletHtmlHelper.printMessage(out, message, true);

            out.println("<p><a href='addStudent.html'>Add Student</a> | ");
            out.println("<a href='AdminDashboardServlet'>Dashboard</a></p>");

            out.println("<table>");
            out.println("<tr><th>ID</th><th>Roll No</th><th>Name</th><th>Email</th><th>Course</th><th>Semester</th><th>Actions</th></tr>");

            for (Student s : students) {
                out.println("<tr>");
                out.println("<td>" + s.getStudentId() + "</td>");
                out.println("<td>" + ServletHtmlHelper.escape(s.getRollNo()) + "</td>");
                out.println("<td>" + ServletHtmlHelper.escape(s.getName()) + "</td>");
                out.println("<td>" + ServletHtmlHelper.escape(s.getEmail()) + "</td>");
                out.println("<td>" + ServletHtmlHelper.escape(s.getCourse()) + "</td>");
                out.println("<td>" + s.getSemester() + "</td>");
                out.println("<td>");
                out.println("<a href='EditStudentServlet?id=" + s.getStudentId() + "'>Edit</a> | ");
                out.println("<a href='DeleteStudentServlet?id=" + s.getStudentId() + "' onclick=\"return confirm('Delete this student?');\">Delete</a> | ");
                out.println("<a href='ViewResultServlet?studentId=" + s.getStudentId() + "'>Result</a>");
                out.println("</td>");
                out.println("</tr>");
            }

            if (students.isEmpty()) {
                out.println("<tr><td colspan='7'>No students found. Add students using the application.</td></tr>");
            }

            out.println("</table>");
            ServletHtmlHelper.printPageEnd(out);
        } catch (SQLException e) {
            e.printStackTrace();
            out.println("<html><body><h3>Database connection failed.</h3></body></html>");
        }
    }
}
