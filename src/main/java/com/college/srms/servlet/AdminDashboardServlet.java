package com.college.srms.servlet;

import com.college.srms.dao.ResultDAO;
import com.college.srms.dao.StudentDAO;
import com.college.srms.dao.SubjectDAO;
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

@WebServlet(name = "AdminDashboardServlet", urlPatterns = {"/AdminDashboardServlet"})
public class AdminDashboardServlet extends HttpServlet {

    private final StudentDAO studentDAO = new StudentDAO();
    private final SubjectDAO subjectDAO = new SubjectDAO();
    private final ResultDAO resultDAO = new ResultDAO();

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
            int totalStudents = studentDAO.countStudents();
            int totalSubjects = subjectDAO.countSubjects();
            int totalResults = resultDAO.countResults();
            String adminName = (String) session.getAttribute("adminUsername");

            ServletHtmlHelper.printPageStart(out, "Admin Dashboard");
            out.println("<h1>STUDENT RESULT MANAGEMENT SYSTEM</h1>");
            out.println("<h2>Welcome Admin" + (adminName != null ? " - " + ServletHtmlHelper.escape(adminName) : "") + "</h2>");

            out.println("<div class=\"summary-grid\">");
            out.println("<div class=\"summary-item\"><span>Total Students</span><strong>" + totalStudents + "</strong></div>");
            out.println("<div class=\"summary-item\"><span>Total Subjects</span><strong>" + totalSubjects + "</strong></div>");
            out.println("<div class=\"summary-item\"><span>Total Results</span><strong>" + totalResults + "</strong></div>");
            out.println("</div>");

            out.println("<ul class=\"menu-list\">");
            out.println("<li><a href='addStudent.html'>Add Student</a></li>");
            out.println("<li><a href='ViewStudentServlet'>View Students</a></li>");
            out.println("<li><a href='addSubject.html'>Add Subject</a></li>");
            out.println("<li><a href='ViewSubjectServlet'>View Subjects</a></li>");
            out.println("<li><a href='AddResultServlet'>Enter Marks</a></li>");
            out.println("<li><a href='ViewResultServlet'>View Results</a></li>");
            out.println("<li><a href='searchStudent.html'>Search Student</a></li>");
            out.println("<li><a href='AdminLogoutServlet'>Logout</a></li>");
            out.println("</ul>");

            ServletHtmlHelper.printPageEnd(out);
        } catch (SQLException e) {
            e.printStackTrace();
            out.println("<html><body><h3>Database connection failed.</h3>");
            out.println("<p>Please check MySQL server and database configuration.</p></body></html>");
        }
    }
}
