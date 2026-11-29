package com.src.mn;

import java.io.IOException;

import com.src.exception.StudentException;
import com.src.service.StudentServiceImpl;
import com.src.service.StudentServiceInterface;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class DeleteStudent extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final transient StudentServiceInterface ssi = new StudentServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("main.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int id = StudentFormReader.readInt(request, "id", "Student ID");
            ssi.delete(id);
            request.getSession().setAttribute("message", "Student " + id + " deleted successfully.");
        } catch (StudentException e) {
            request.getSession().setAttribute("error", e.getMessage());
        }
        response.sendRedirect("main.jsp");
    }
}
