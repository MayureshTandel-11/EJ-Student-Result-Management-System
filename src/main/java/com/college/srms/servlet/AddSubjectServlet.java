package com.college.srms.servlet;

import com.college.srms.dao.SubjectDAO;
import com.college.srms.model.Subject;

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

@WebServlet(name = "AddSubjectServlet", urlPatterns = {"/AddSubjectServlet"})
public class AddSubjectServlet extends HttpServlet {

    private final SubjectDAO subjectDAO = new SubjectDAO();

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

        String subjectCode = request.getParameter("subjectCode");
        String subjectName = request.getParameter("subjectName");
        String maxMarksText = request.getParameter("maxMarks");

        if (isBlank(subjectCode) || isBlank(subjectName) || isBlank(maxMarksText)) {
            out.println("<html><body><h3>All fields are required.</h3><a href='addSubject.html'>Back</a></body></html>");
            return;
        }

        int maxMarks;
        try {
            maxMarks = Integer.parseInt(maxMarksText.trim());
            if (maxMarks <= 0) {
                out.println("<html><body><h3>Maximum marks must be greater than zero.</h3><a href='addSubject.html'>Back</a></body></html>");
                return;
            }
        } catch (NumberFormatException ex) {
            out.println("<html><body><h3>Maximum marks must be numeric.</h3><a href='addSubject.html'>Back</a></body></html>");
            return;
        }

        try {
            if (subjectDAO.subjectCodeExists(subjectCode)) {
                out.println("<html><body><h3>Subject code already exists.</h3><a href='addSubject.html'>Back</a></body></html>");
                return;
            }

            Subject subject = new Subject();
            subject.setSubjectCode(subjectCode.trim());
            subject.setSubjectName(subjectName.trim());
            subject.setMaxMarks(maxMarks);

            if (subjectDAO.addSubject(subject)) {
                request.setAttribute("message", "Subject Added Successfully");
                RequestDispatcher rd = request.getRequestDispatcher("ViewSubjectServlet");
                rd.forward(request, response);
            } else {
                out.println("<html><body><h3>Failed to add subject.</h3></body></html>");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            out.println("<html><body><h3>Database connection failed.</h3></body></html>");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
