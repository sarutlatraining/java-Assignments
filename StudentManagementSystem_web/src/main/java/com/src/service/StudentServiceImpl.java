package com.src.service;

import java.util.List;
import java.util.regex.Pattern;

import com.src.dao.StudentDaoImplementation;
import com.src.dao.StudentDaoInterface;
import com.src.exception.StudentException;
import com.src.model.Student;

public class StudentServiceImpl implements StudentServiceInterface {

    private static final Pattern NAME = Pattern.compile("[A-Za-z. ]{1,40}");
    private static final Pattern EMAIL = Pattern.compile("[^\\s@]+@[^\\s@]+\\.[^\\s@]+");

    private final StudentDaoInterface sdao;

    public StudentServiceImpl() {
        this(new StudentDaoImplementation());
    }

    public StudentServiceImpl(StudentDaoInterface sdao) {
        this.sdao = sdao;
    }

    @Override
    public int add(Student s) throws StudentException {
        validate(s);
        if (sdao.display(s.getStdid()) != null) {
            throw new StudentException("Student with ID " + s.getStdid() + " already exists.");
        }
        return sdao.add(s);
    }

    @Override
    public int delete(int stdid) throws StudentException {
        if (sdao.display(stdid) == null) {
            throw new StudentException("Student with ID " + stdid + " not found.");
        }
        return sdao.delete(stdid);
    }

    @Override
    public int update(Student s) throws StudentException {
        validate(s);
        if (sdao.display(s.getStdid()) == null) {
            throw new StudentException("Student with ID " + s.getStdid() + " not found.");
        }
        return sdao.update(s);
    }

    @Override
    public Student display(int stdid) throws StudentException {
        return sdao.display(stdid);
    }

    @Override
    public List<Student> display() throws StudentException {
        return sdao.display();
    }

    @Override
    public int totalNoOfStudents() throws StudentException {
        return sdao.totalNoOfStudents();
    }

    private void validate(Student s) throws StudentException {
        if (s.getStdid() <= 0) {
            throw new StudentException("Student ID must be a positive number.");
        }
        if (s.getStdname() == null || !NAME.matcher(s.getStdname()).matches()) {
            throw new StudentException("Name may contain only letters, spaces and dots (max 40 characters).");
        }
        if (s.getStdmobileno() < 1000000000L || s.getStdmobileno() > 9999999999L) {
            throw new StudentException("Mobile number must be exactly 10 digits.");
        }
        if (s.getStdemailid() == null || s.getStdemailid().length() > 50
                || !EMAIL.matcher(s.getStdemailid()).matches()) {
            throw new StudentException("Please enter a valid email address (max 50 characters).");
        }
        int[] marks = {s.getStdm1marks(), s.getStdm2marks(), s.getStdm3marks()};
        for (int i = 0; i < marks.length; i++) {
            if (marks[i] < 0 || marks[i] > 100) {
                throw new StudentException("M" + (i + 1) + " marks must be between 0 and 100.");
            }
        }
    }
}
