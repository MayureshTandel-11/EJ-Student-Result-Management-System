package com.college.srms.servlet;

import com.college.srms.dao.ResultDAO;
import com.college.srms.dao.StudentDAO;
import com.college.srms.dao.SubjectDAO;
import com.college.srms.model.Result;
import com.college.srms.model.Student;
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

@WebServlet(name = "AddResultServlet", urlPatterns = {"/AddResultServlet"})
public class AddResultServlet extends HttpServlet {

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
            List<Student> students = studentDAO.getAllStudentsOrderByName();
            List<Subject> subjects = subjectDAO.getAllSubjectsOrderByName();

            ServletHtmlHelper.printPageStart(out, "Add Result");
            out.println("<h1>Add Result</h1>");
            out.println("<form action='AddResultServlet' method='post'>");

            out.println("<div class='form-group'><label>Student</label><select name='studentId' required>");
            out.println("<option value=''>Select Student</option>");
            for (Student s : students) {
                out.println("<option value='" + s.getStudentId() + "'>"
                        + ServletHtmlHelper.escape(s.getRollNo() + " - " + s.getName()) + "</option>");
            }
            out.println("</select></div>");

            out.println("<div class='form-group'><label>Subject</label><select name='subjectId' required>");
            out.println("<option value=''>Select Subject</option>");
            for (Subject sub : subjects) {
                out.println("<option value='" + sub.getSubjectId() + "'>"
                        + ServletHtmlHelper.escape(sub.getSubjectCode() + " - " + sub.getSubjectName())
                        + " (Max: " + sub.getMaxMarks() + ")</option>");
            }
            out.println("</select></div>");

            out.println("<div class='form-group'><label>Marks</label><input type='number' name='marks' min='0' required></div>");
            out.println("<div class='form-group'><label>Exam Type</label><input type='text' name='examType' value='Final' required></div>");
            out.println("<button type='submit' class='btn btn-primary'>Add Result</button>");
            out.println("<a class='btn btn-secondary' href='AdminDashboardServlet'>Back</a>");
            out.println("</form>");
            ServletHtmlHelper.printPageEnd(out);
        } catch (SQLException e) {
            e.printStackTrace();
            out.println("<html><body><h3>Database connection failed.</h3></body></html>");
        }
    }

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

        String studentIdText = request.getParameter("studentId");
        String subjectIdText = request.getParameter("subjectId");
        String marksText = request.getParameter("marks");
        String examType = request.getParameter("examType");

        if (isBlank(studentIdText) || isBlank(subjectIdText) || isBlank(marksText) || isBlank(examType)) {
            out.println("<html><body><h3>All fields are required.</h3><a href='AddResultServlet'>Back</a></body></html>");
            return;
        }

        try {
            int studentId = Integer.parseInt(studentIdText.trim());
            int subjectId = Integer.parseInt(subjectIdText.trim());
            Subject subject = subjectDAO.getSubjectById(subjectId);

            if (subject == null) {
                out.println("<html><body><h3>Selected subject not found.</h3></body></html>");
                return;
            }

            int marks = Integer.parseInt(marksText.trim());
            if (marks < 0 || marks > subject.getMaxMarks()) {
                out.println("<html><body><h3>Invalid Marks. Marks must be between 0 and " + subject.getMaxMarks() + ".</h3>");
                out.println("<a href='AddResultServlet'>Back</a></body></html>");
                return;
            }

            if (resultDAO.resultExists(studentId, subjectId, examType, 0)) {
                out.println("<html><body><h3>Result already exists for this student, subject and exam type.</h3></body></html>");
                return;
            }

            Result result = new Result();
            result.setStudentId(studentId);
            result.setSubjectId(subjectId);
            result.setMarks(marks);
            result.setExamType(examType.trim());

            if (resultDAO.addResult(result)) {
                response.sendRedirect("ViewResultServlet?studentId=" + studentId + "&message=Result Added Successfully");
            } else {
                out.println("<html><body><h3>Failed to add result.</h3></body></html>");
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
