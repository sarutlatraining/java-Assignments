package com.chandra.sms.exception;

public class StudentNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public StudentNotFoundException(int stdid) {
        super("Student with ID " + stdid + " not found.");
    }
}
