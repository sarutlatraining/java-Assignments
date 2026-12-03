package com.src.dao;

import java.util.List;

import com.src.exception.StudentException;
import com.src.model.Student;

public interface StudentDaoInterface {

    int add(Student s) throws StudentException;

    int delete(int stdid) throws StudentException;

    int update(Student s) throws StudentException;

    Student display(int stdid) throws StudentException;

    List<Student> display() throws StudentException;

    int totalNoOfStudents() throws StudentException;
}
