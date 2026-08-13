package com.college.srms.servlet;

import com.college.srms.util.ServletHtmlHelper;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet(name = "StudentDashboardServlet", urlPatterns = {"/StudentDashboardServlet"})
public class StudentDashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("studentId") == null) {
            response.sendRedirect("studentLogin.html");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String studentName = (String) session.getAttribute("studentName");
        String rollNo = (String) session.getAttribute("rollNo");

        ServletHtmlHelper.printPageStart(out, "Student Dashboard");
        out.println("<h1>Student Dashboard</h1>");
        out.println("<h2>Welcome, " + ServletHtmlHelper.escape(studentName) + "</h2>");
        out.println("<p><strong>Roll Number:</strong> " + ServletHtmlHelper.escape(rollNo) + "</p>");
        out.println("<ul class='menu-list'>");
        out.println("<li><a href='StudentResultServlet'>View My Result</a></li>");
        out.println("<li><a href='StudentLogoutServlet'>Logout</a></li>");
        out.println("</ul>");
        ServletHtmlHelper.printPageEnd(out);
    }
}
