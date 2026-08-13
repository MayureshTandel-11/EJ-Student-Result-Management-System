package com.college.srms.servlet;

import com.college.srms.dao.StudentDAO;
import com.college.srms.model.Student;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;

@WebServlet(name = "AddStudentServlet", urlPatterns = {"/AddStudentServlet"})
public class AddStudentServlet extends HttpServlet {

    private final StudentDAO studentDAO = new StudentDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("adminLoggedIn") == null) {
            response.sendRedirect("adminLogin.html");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String rollNo = request.getParameter("rollNo");
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String course = request.getParameter("course");
        String semesterText = request.getParameter("semester");
        String password = request.getParameter("password");

        if (isBlank(rollNo) || isBlank(name) || isBlank(course) || isBlank(semesterText) || isBlank(password)) {
            out.println("<html><body><h3>Roll number, name, course, semester and password are required.</h3>");
            out.println("<a href='addStudent.html'>Back</a></body></html>");
            return;
        }

        int semester;
        try {
            semester = Integer.parseInt(semesterText.trim());
            if (semester < 1 || semester > 12) {
                out.println("<html><body><h3>Semester must be between 1 and 12.</h3><a href='addStudent.html'>Back</a></body></html>");
                return;
            }
        } catch (NumberFormatException ex) {
            out.println("<html><body><h3>Semester must be numeric.</h3><a href='addStudent.html'>Back</a></body></html>");
            return;
        }

        try {
            if (studentDAO.rollNoExists(rollNo)) {
                out.println("<html><body><h3>Roll number already exists.</h3><a href='addStudent.html'>Back</a></body></html>");
                return;
            }

            Student student = new Student();
            student.setRollNo(rollNo.trim());
            student.setName(name.trim());
            student.setEmail(email != null ? email.trim() : "");
            student.setCourse(course.trim());
            student.setSemester(semester);
            student.setPassword(password);

            if (studentDAO.addStudent(student)) {
                request.setAttribute("message", "Student Added Successfully");
                RequestDispatcher rd = request.getRequestDispatcher("ViewStudentServlet");
                rd.forward(request, response);
            } else {
                out.println("<html><body><h3>Failed to add student.</h3><a href='addStudent.html'>Back</a></body></html>");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            out.println("<html><body><h3>Database connection failed.</h3>");
            out.println("<p>Please check MySQL server and database configuration.</p></body></html>");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
