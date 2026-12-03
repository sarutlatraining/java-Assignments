package com.src.mn;

import com.src.exception.StudentException;
import com.src.model.Student;

import jakarta.servlet.http.HttpServletRequest;

final class StudentFormReader {

    private StudentFormReader() {
    }

    static Student read(HttpServletRequest request) throws StudentException {
        int id = readInt(request, "stdid", "Student ID");
        String name = readText(request, "stdname", "Student name").replaceAll("\\s+", " ");
        long mobile = readMobile(request);
        String email = readText(request, "stdemailid", "Email ID").toLowerCase();
        int m1 = readInt(request, "stdm1marks", "M1 marks");
        int m2 = readInt(request, "stdm2marks", "M2 marks");
        int m3 = readInt(request, "stdm3marks", "M3 marks");
        return new Student(id, name, mobile, email, m1, m2, m3);
    }

    static int readInt(HttpServletRequest request, String field, String label) throws StudentException {
        String value = readText(request, field, label);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new StudentException(label + " must be a whole number.");
        }
    }

    private static long readMobile(HttpServletRequest request) throws StudentException {
        String value = readText(request, "stdmob", "Mobile number");
        if (!value.matches("[0-9]{10}") || value.startsWith("0")) {
            throw new StudentException("Mobile number must be exactly 10 digits and not start with 0.");
        }
        return Long.parseLong(value);
    }

    private static String readText(HttpServletRequest request, String field, String label)
            throws StudentException {
        String value = request.getParameter(field);
        if (value == null || value.trim().isEmpty()) {
            throw new StudentException(label + " is required.");
        }
        return value.trim();
    }
}
