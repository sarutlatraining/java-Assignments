package com.src.mn;

import java.io.IOException;

import com.src.exception.StudentException;
import com.src.model.Student;
import com.src.service.StudentServiceImpl;
import com.src.service.StudentServiceInterface;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class AddStudent extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient StudentServiceInterface ssi = new StudentServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("register.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Student s = StudentFormReader.read(request);
            ssi.add(s);
            request.getSession().setAttribute("message", "Student " + s.getStdname() + " added successfully.");
            response.sendRedirect("main.jsp");
        } catch (StudentException e) {
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("register.jsp").forward(request, response);
        }
    }
}
