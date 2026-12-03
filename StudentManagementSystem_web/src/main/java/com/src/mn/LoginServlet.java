package com.src.mn;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String u = request.getParameter("uname");
        String p = request.getParameter("pwd");

        String adminUser = initParam("adminUsername", "admin");
        String adminPassword = initParam("adminPassword", "admin");

        if (u != null && p != null && u.trim().equals(adminUser) && p.equals(adminPassword)) {
            HttpSession old = request.getSession(false);
            if (old != null) {
                old.invalidate();
            }
            HttpSession session = request.getSession(true);
            session.setAttribute("user", adminUser);
            response.sendRedirect("main.jsp");
        } else {
            request.setAttribute("error", "Wrong username or password.");
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
    }

    private String initParam(String name, String defaultValue) {
        String value = getServletContext().getInitParameter(name);
        return value == null ? defaultValue : value;
    }
}
