package com.college.srms.servlet;

import com.college.srms.dao.SubjectDAO;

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

@WebServlet(name = "DeleteSubjectServlet", urlPatterns = {"/DeleteSubjectServlet"})
public class DeleteSubjectServlet extends HttpServlet {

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
            if (subjectDAO.deleteSubject(Integer.parseInt(idText.trim()))) {
                request.setAttribute("message", "Subject Deleted Successfully");
            } else {
                request.setAttribute("message", "Subject could not be deleted.");
            }
            RequestDispatcher rd = request.getRequestDispatcher("ViewSubjectServlet");
            rd.forward(request, response);
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            out.println("<html><body><h3>Unable to delete subject.</h3></body></html>");
        }
    }
}
