package com.college.srms.servlet;

import com.college.srms.dao.AdminDAO;
import com.college.srms.model.Admin;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;

@WebServlet(name = "AdminLoginServlet", urlPatterns = {"/AdminLoginServlet"})
public class AdminLoginServlet extends HttpServlet {

    private final AdminDAO adminDAO = new AdminDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            out.println("<html><body><h3>Username and password are required.</h3>");
            out.println("<a href='adminLogin.html'>Back to Login</a></body></html>");
            return;
        }

        try {
            Admin admin = adminDAO.authenticate(username, password);
            if (admin != null) {
                HttpSession session = request.getSession(true);
                session.setAttribute("adminLoggedIn", true);
                session.setAttribute("adminUsername", admin.getUsername());
                response.sendRedirect("AdminDashboardServlet");
            } else {
                out.println("<html><body><h3>Invalid username or password.</h3>");
                out.println("<a href='adminLogin.html'>Back to Login</a></body></html>");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            out.println("<html><body><h3>Database connection failed.</h3>");
            out.println("<p>Please check MySQL server and database configuration.</p>");
            out.println("<a href='adminLogin.html'>Back</a></body></html>");
        }
    }
}
