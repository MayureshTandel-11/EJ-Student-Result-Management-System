package com.college.srms.servlet;

import com.college.srms.dao.StudentDAO;
import com.college.srms.model.Student;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;

@WebServlet(name = "StudentLoginServlet", urlPatterns = {"/StudentLoginServlet"})
public class StudentLoginServlet extends HttpServlet {

    private final StudentDAO studentDAO = new StudentDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String rollNo = request.getParameter("rollNo");
        String password = request.getParameter("password");

        if (rollNo == null || rollNo.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            out.println("<html><body><h3>Roll number and password are required.</h3>");
            out.println("<a href='studentLogin.html'>Back</a></body></html>");
            return;
        }

        try {
            Student student = studentDAO.authenticate(rollNo, password);
            if (student != null) {
                HttpSession session = request.getSession(true);
                session.setAttribute("studentId", student.getStudentId());
                session.setAttribute("studentName", student.getName());
                session.setAttribute("rollNo", student.getRollNo());
                response.sendRedirect("StudentDashboardServlet");
            } else {
                out.println("<html><body><h3>Invalid username or password.</h3>");
                out.println("<a href='studentLogin.html'>Back to Login</a></body></html>");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            out.println("<html><body><h3>Database connection failed.</h3></body></html>");
        }
    }
}
