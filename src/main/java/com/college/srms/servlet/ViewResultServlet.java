package com.college.srms.servlet;

import com.college.srms.dao.ResultDAO;
import com.college.srms.dao.StudentDAO;
import com.college.srms.dao.SubjectDAO;
import com.college.srms.model.Result;
import com.college.srms.model.Student;
import com.college.srms.model.Subject;
import com.college.srms.util.GradeCalculator;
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

@WebServlet(name = "ViewResultServlet", urlPatterns = {"/ViewResultServlet"})
public class ViewResultServlet extends HttpServlet {

    private final ResultDAO resultDAO = new ResultDAO();
    private final StudentDAO studentDAO = new StudentDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        boolean isAdmin = session != null && session.getAttribute("adminLoggedIn") != null;

        if (!isAdmin) {
            response.sendRedirect("adminLogin.html");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String studentIdText = request.getParameter("studentId");
        String message = request.getParameter("message");

        try {
            List<Student> students = studentDAO.getAllStudents();

            ServletHtmlHelper.printPageStart(out, "View Result");
            out.println("<h1>View Result</h1>");
            ServletHtmlHelper.printMessage(out, message, true);

            out.println("<form method='get' action='ViewResultServlet'>");
            out.println("<label>Select Student: </label>");
            out.println("<select name='studentId' required>");
            out.println("<option value=''>Select Student</option>");
            for (Student s : students) {
                String selected = studentIdText != null && studentIdText.equals(String.valueOf(s.getStudentId())) ? " selected" : "";
                out.println("<option value='" + s.getStudentId() + "'" + selected + ">"
                        + ServletHtmlHelper.escape(s.getRollNo() + " - " + s.getName()) + "</option>");
            }
            out.println("</select> <button type='submit' class='btn btn-primary'>View Result</button>");
            out.println("</form>");

            if (studentIdText != null && !studentIdText.trim().isEmpty()) {
                int studentId = Integer.parseInt(studentIdText.trim());
                Student student = studentDAO.getStudentById(studentId);
                if (student == null) {
                    out.println("<p>Student not found.</p>");
                } else {
                    printStudentResult(out, student, resultDAO.getResultsByStudentId(studentId), true);
                }
            } else {
                out.println("<h2>All Results</h2>");
                out.println("<table>");
                out.println("<tr><th>Roll No</th><th>Student</th><th>Subject</th><th>Marks</th><th>Max</th><th>Exam</th><th>Actions</th></tr>");
                List<Result> allResults = resultDAO.getAllResultsWithDetails();
                for (Result r : allResults) {
                    out.println("<tr>");
                    out.println("<td>" + ServletHtmlHelper.escape(r.getRollNo()) + "</td>");
                    out.println("<td>" + ServletHtmlHelper.escape(r.getStudentName()) + "</td>");
                    out.println("<td>" + ServletHtmlHelper.escape(r.getSubjectName()) + "</td>");
                    out.println("<td>" + r.getMarks() + "</td>");
                    out.println("<td>" + r.getMaxMarks() + "</td>");
                    out.println("<td>" + ServletHtmlHelper.escape(r.getExamType()) + "</td>");
                    out.println("<td><a href='UpdateResultServlet?id=" + r.getResultId() + "'>Edit</a> | ");
                    out.println("<a href='DeleteResultServlet?id=" + r.getResultId() + "'>Delete</a></td>");
                    out.println("</tr>");
                }
                if (allResults.isEmpty()) {
                    out.println("<tr><td colspan='7'>No results found.</td></tr>");
                }
                out.println("</table>");
            }

            out.println("<p><a href='AdminDashboardServlet'>Back to Dashboard</a></p>");
            ServletHtmlHelper.printPageEnd(out);
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            out.println("<html><body><h3>Database connection failed.</h3></body></html>");
        }
    }

    static void printStudentResult(PrintWriter out, Student student, List<Result> results, boolean showAdminLinks) {

        out.println("<h2>Result for " + ServletHtmlHelper.escape(student.getName()) + "</h2>");
        out.println("<p><strong>Roll No:</strong> " + ServletHtmlHelper.escape(student.getRollNo()) + "</p>");
        out.println("<p><strong>Course:</strong> " + ServletHtmlHelper.escape(student.getCourse()) + "</p>");
        out.println("<p><strong>Semester:</strong> " + student.getSemester() + "</p>");

        if (results == null || results.isEmpty()) {
            out.println("<p>No result found for this student.</p>");
            return;
        }

        out.println("<table>");
        out.println("<tr><th>Subject</th><th>Marks</th><th>Max Marks</th><th>Exam Type</th>");
        if (showAdminLinks) {
            out.println("<th>Actions</th>");
        }
        out.println("</tr>");

        for (Result r : results) {
            out.println("<tr>");
            out.println("<td>" + ServletHtmlHelper.escape(r.getSubjectName()) + "</td>");
            out.println("<td>" + r.getMarks() + "</td>");
            out.println("<td>" + r.getMaxMarks() + "</td>");
            out.println("<td>" + ServletHtmlHelper.escape(r.getExamType()) + "</td>");
            if (showAdminLinks) {
                out.println("<td><a href='UpdateResultServlet?id=" + r.getResultId() + "'>Edit</a> | ");
                out.println("<a href='DeleteResultServlet?id=" + r.getResultId() + "'>Delete</a></td>");
            }
            out.println("</tr>");
        }
        out.println("</table>");

        int total = GradeCalculator.calculateTotalMarks(results);
        int maxTotal = GradeCalculator.calculateMaxTotal(results);
        double percentage = GradeCalculator.calculatePercentage(total, maxTotal);
        String grade = GradeCalculator.calculateGrade(percentage);
        String passFail = GradeCalculator.determinePassFail(results);

        out.println("<div class='summary-grid'>");
        out.println("<div class='summary-item'><span>Total</span><strong>" + total + " / " + maxTotal + "</strong></div>");
        out.println("<div class='summary-item'><span>Percentage</span><strong>" + String.format("%.2f", percentage) + "%</strong></div>");
        out.println("<div class='summary-item'><span>Grade</span><strong>" + grade + "</strong></div>");
        out.println("<div class='summary-item'><span>Result</span><strong class='" + ("PASS".equals(passFail) ? "status-pass" : "status-fail") + "'>" + passFail + "</strong></div>");
        out.println("</div>");
    }
}
