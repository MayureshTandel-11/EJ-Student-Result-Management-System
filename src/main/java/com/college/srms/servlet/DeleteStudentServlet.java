package com.college.srms.servlet;

import com.college.srms.dao.StudentDAO;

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

@WebServlet(name = "DeleteStudentServlet", urlPatterns = {"/DeleteStudentServlet"})
public class DeleteStudentServlet extends HttpServlet {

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
            if (studentDAO.deleteStudent(Integer.parseInt(idText.trim()))) {
                request.setAttribute("message", "Student Deleted Successfully");
            } else {
                request.setAttribute("message", "Student could not be deleted.");
            }
            RequestDispatcher rd = request.getRequestDispatcher("ViewStudentServlet");
            rd.forward(request, response);
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            out.println("<html><body><h3>Unable to delete student.</h3></body></html>");
        }
    }
}
