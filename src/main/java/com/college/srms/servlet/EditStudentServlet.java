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

@WebServlet(name = "EditStudentServlet", urlPatterns = {"/EditStudentServlet"})
public class EditStudentServlet extends HttpServlet {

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

        String idText = request.getParameter("id");
        if (idText == null || idText.trim().isEmpty()) {
            response.sendRedirect("ViewStudentServlet");
            return;
        }

        try {
            Student student = studentDAO.getStudentById(Integer.parseInt(idText.trim()));
            if (student == null) {
                out.println("<html><body><h3>Student not found.</h3><a href='ViewStudentServlet'>Back</a></body></html>");
                return;
            }

            ServletHtmlHelper.printPageStart(out, "Edit Student");
            out.println("<h1>Edit Student</h1>");
            out.println("<form action='UpdateStudentServlet' method='post'>");
            out.println("<input type='hidden' name='studentId' value='" + student.getStudentId() + "'>");
            out.println("<div class='form-group'><label>Roll Number</label>");
            out.println("<input type='text' name='rollNo' value='" + ServletHtmlHelper.escape(student.getRollNo()) + "' required></div>");
            out.println("<div class='form-group'><label>Name</label>");
            out.println("<input type='text' name='name' value='" + ServletHtmlHelper.escape(student.getName()) + "' required></div>");
            out.println("<div class='form-group'><label>Email</label>");
            out.println("<input type='email' name='email' value='" + ServletHtmlHelper.escape(student.getEmail()) + "'></div>");
            out.println("<div class='form-group'><label>Course</label>");
            out.println("<input type='text' name='course' value='" + ServletHtmlHelper.escape(student.getCourse()) + "' required></div>");
            out.println("<div class='form-group'><label>Semester</label>");
            out.println("<input type='number' name='semester' min='1' max='12' value='" + student.getSemester() + "' required></div>");
            out.println("<div class='form-group'><label>Password</label>");
            out.println("<input type='password' name='password' value='" + ServletHtmlHelper.escape(student.getPassword()) + "' required></div>");
            out.println("<button type='submit' class='btn btn-primary'>Update Student</button>");
            out.println("<a class='btn btn-secondary' href='ViewStudentServlet'>Cancel</a>");
            out.println("</form>");
            ServletHtmlHelper.printPageEnd(out);
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            out.println("<html><body><h3>Unable to load student.</h3></body></html>");
        }
    }
}
