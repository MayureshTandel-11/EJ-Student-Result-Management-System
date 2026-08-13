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

@WebServlet(name = "UpdateStudentServlet", urlPatterns = {"/UpdateStudentServlet"})
public class UpdateStudentServlet extends HttpServlet {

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

        String idText = request.getParameter("studentId");
        String rollNo = request.getParameter("rollNo");
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String course = request.getParameter("course");
        String semesterText = request.getParameter("semester");
        String password = request.getParameter("password");

        if (isBlank(idText) || isBlank(rollNo) || isBlank(name) || isBlank(course) || isBlank(semesterText) || isBlank(password)) {
            out.println("<html><body><h3>Required fields cannot be empty.</h3></body></html>");
            return;
        }

        try {
            int studentId = Integer.parseInt(idText.trim());
            int semester = Integer.parseInt(semesterText.trim());

            if (studentDAO.rollNoExists(rollNo, studentId)) {
                out.println("<html><body><h3>Roll number already exists.</h3><a href='ViewStudentServlet'>Back</a></body></html>");
                return;
            }

            Student student = new Student();
            student.setStudentId(studentId);
            student.setRollNo(rollNo.trim());
            student.setName(name.trim());
            student.setEmail(email != null ? email.trim() : "");
            student.setCourse(course.trim());
            student.setSemester(semester);
            student.setPassword(password);

            if (studentDAO.updateStudent(student)) {
                request.setAttribute("message", "Student Updated Successfully");
                RequestDispatcher rd = request.getRequestDispatcher("ViewStudentServlet");
                rd.forward(request, response);
            } else {
                out.println("<html><body><h3>Failed to update student.</h3></body></html>");
            }
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            out.println("<html><body><h3>Database connection failed.</h3></body></html>");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
