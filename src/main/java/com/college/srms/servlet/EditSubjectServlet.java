package com.college.srms.servlet;

import com.college.srms.dao.SubjectDAO;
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

@WebServlet(name = "EditSubjectServlet", urlPatterns = {"/EditSubjectServlet"})
public class EditSubjectServlet extends HttpServlet {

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
            response.sendRedirect("ViewSubjectServlet");
            return;
        }

        try {
            Subject subject = subjectDAO.getSubjectById(Integer.parseInt(idText.trim()));
            if (subject == null) {
                out.println("<html><body><h3>Subject not found.</h3></body></html>");
                return;
            }

            ServletHtmlHelper.printPageStart(out, "Edit Subject");
            out.println("<h1>Edit Subject</h1>");
            out.println("<form action='UpdateSubjectServlet' method='post'>");
            out.println("<input type='hidden' name='subjectId' value='" + subject.getSubjectId() + "'>");
            out.println("<div class='form-group'><label>Subject Code</label>");
            out.println("<input type='text' name='subjectCode' value='" + ServletHtmlHelper.escape(subject.getSubjectCode()) + "' required></div>");
            out.println("<div class='form-group'><label>Subject Name</label>");
            out.println("<input type='text' name='subjectName' value='" + ServletHtmlHelper.escape(subject.getSubjectName()) + "' required></div>");
            out.println("<div class='form-group'><label>Maximum Marks</label>");
            out.println("<input type='number' name='maxMarks' min='1' value='" + subject.getMaxMarks() + "' required></div>");
            out.println("<button type='submit' class='btn btn-primary'>Update Subject</button>");
            out.println("<a class='btn btn-secondary' href='ViewSubjectServlet'>Cancel</a>");
            out.println("</form>");
            ServletHtmlHelper.printPageEnd(out);
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            out.println("<html><body><h3>Unable to load subject.</h3></body></html>");
        }
    }
}
