package com.college.srms.servlet;

import com.college.srms.dao.ResultDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;

@WebServlet(name = "DeleteResultServlet", urlPatterns = {"/DeleteResultServlet"})
public class DeleteResultServlet extends HttpServlet {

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
        String idText = request.getParameter("id");

        if (idText == null || idText.trim().isEmpty()) {
            response.sendRedirect("ViewResultServlet");
            return;
        }

        try {
            int resultId = Integer.parseInt(idText.trim());
            com.college.srms.model.Result result = resultDAO.getResultById(resultId);
            int studentId = result != null ? result.getStudentId() : 0;

            if (resultDAO.deleteResult(resultId)) {
                if (studentId > 0) {
                    response.sendRedirect("ViewResultServlet?studentId=" + studentId + "&message=Result Deleted Successfully");
                } else {
                    response.sendRedirect("ViewResultServlet?message=Result Deleted Successfully");
                }
            } else {
                out.println("<html><body><h3>Result could not be deleted.</h3></body></html>");
            }
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            out.println("<html><body><h3>Unable to delete result.</h3></body></html>");
        }
    }
}
