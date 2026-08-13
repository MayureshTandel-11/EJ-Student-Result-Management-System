package com.college.srms.servlet;

import com.college.srms.dao.ResultDAO;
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

@WebServlet(name = "StudentResultServlet", urlPatterns = {"/StudentResultServlet"})
public class StudentResultServlet extends HttpServlet {

    private final ResultDAO resultDAO = new ResultDAO();
    private final StudentDAO studentDAO = new StudentDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("studentId") == null) {
            response.sendRedirect("studentLogin.html");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        try {
            int studentId = (Integer) session.getAttribute("studentId");
            Student student = studentDAO.getStudentById(studentId);

            if (student == null) {
                out.println("<html><body><h3>Student not found.</h3></body></html>");
                return;
            }

            ServletHtmlHelper.printPageStart(out, "Student Result");
            out.println("<h1>STUDENT RESULT</h1>");
            ViewResultServlet.printStudentResult(out, student, resultDAO.getResultsByStudentId(studentId), false);
            out.println("<p><a href='StudentDashboardServlet'>Back</a> | <a href='StudentLogoutServlet'>Logout</a></p>");
            ServletHtmlHelper.printPageEnd(out);
        } catch (SQLException e) {
            e.printStackTrace();
            out.println("<html><body><h3>Database connection failed.</h3></body></html>");
        }
    }
}
