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

@WebServlet(name = "UpdateResultServlet", urlPatterns = {"/UpdateResultServlet"})
public class UpdateResultServlet extends HttpServlet {

    private final ResultDAO resultDAO = new ResultDAO();
    private final StudentDAO studentDAO = new StudentDAO();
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
        String idText = request.getParameter("id");

        if (idText == null || idText.trim().isEmpty()) {
            response.sendRedirect("ViewResultServlet");
            return;
        }

        try {
            Result result = resultDAO.getResultById(Integer.parseInt(idText.trim()));
            if (result == null) {
                out.println("<html><body><h3>Result not found.</h3></body></html>");
                return;
            }

            List<Student> students = studentDAO.getAllStudents();
            List<Subject> subjects = subjectDAO.getAllSubjects();

            ServletHtmlHelper.printPageStart(out, "Update Result");
            out.println("<h1>Update Result</h1>");
            out.println("<form action='UpdateResultServlet' method='post'>");
            out.println("<input type='hidden' name='resultId' value='" + result.getResultId() + "'>");

            out.println("<div class='form-group'><label>Student</label><select name='studentId' required>");
            for (Student s : students) {
                String selected = s.getStudentId() == result.getStudentId() ? " selected" : "";
                out.println("<option value='" + s.getStudentId() + "'" + selected + ">"
                        + ServletHtmlHelper.escape(s.getRollNo() + " - " + s.getName()) + "</option>");
            }
            out.println("</select></div>");

            out.println("<div class='form-group'><label>Subject</label><select name='subjectId' required>");
            for (Subject sub : subjects) {
                String selected = sub.getSubjectId() == result.getSubjectId() ? " selected" : "";
                out.println("<option value='" + sub.getSubjectId() + "'" + selected + ">"
                        + ServletHtmlHelper.escape(sub.getSubjectCode() + " - " + sub.getSubjectName()) + "</option>");
            }
            out.println("</select></div>");

            out.println("<div class='form-group'><label>Marks</label><input type='number' name='marks' value='" + result.getMarks() + "' required></div>");
            out.println("<div class='form-group'><label>Exam Type</label><input type='text' name='examType' value='" + ServletHtmlHelper.escape(result.getExamType()) + "' required></div>");
            out.println("<button type='submit' class='btn btn-primary'>Update Result</button>");
            out.println("</form>");
            ServletHtmlHelper.printPageEnd(out);
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            out.println("<html><body><h3>Unable to load result.</h3></body></html>");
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

        String resultIdText = request.getParameter("resultId");
        String studentIdText = request.getParameter("studentId");
        String subjectIdText = request.getParameter("subjectId");
        String marksText = request.getParameter("marks");
        String examType = request.getParameter("examType");

        try {
            int resultId = Integer.parseInt(resultIdText.trim());
            int studentId = Integer.parseInt(studentIdText.trim());
            int subjectId = Integer.parseInt(subjectIdText.trim());
            Subject subject = subjectDAO.getSubjectById(subjectId);
            int marks = Integer.parseInt(marksText.trim());

            if (subject == null) {
                out.println("<html><body><h3>Subject not found.</h3></body></html>");
                return;
            }

            if (marks < 0 || marks > subject.getMaxMarks()) {
                out.println("<html><body><h3>Invalid Marks. Marks must be between 0 and " + subject.getMaxMarks() + ".</h3></body></html>");
                return;
            }

            if (resultDAO.resultExists(studentId, subjectId, examType, resultId)) {
                out.println("<html><body><h3>Another result already exists for this combination.</h3></body></html>");
                return;
            }

            Result result = new Result();
            result.setResultId(resultId);
            result.setStudentId(studentId);
            result.setSubjectId(subjectId);
            result.setMarks(marks);
            result.setExamType(examType.trim());

            if (resultDAO.updateResult(result)) {
                response.sendRedirect("ViewResultServlet?studentId=" + studentId + "&message=Result Updated Successfully");
            } else {
                out.println("<html><body><h3>Failed to update result.</h3></body></html>");
            }
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            out.println("<html><body><h3>Database connection failed.</h3></body></html>");
        }
    }
}
