package com.chandra.sms.service;

import java.util.List;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chandra.sms.exception.DuplicateStudentException;
import com.chandra.sms.exception.StudentNotFoundException;
import com.chandra.sms.model.Student;
import com.chandra.sms.repository.StudentRepository;

@Service
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public List<Student> getAll() {
        return repository.findAll();
    }

    public Student getById(int stdid) {
        return repository.findById(stdid).orElseThrow(() -> new StudentNotFoundException(stdid));
    }

    public double classAverage(List<Student> students) {
        return students.stream().mapToDouble(Student::getStdpercentage).average().orElse(0);
    }

    @Transactional
    public Student add(Student student) {
        if (repository.existsById(student.getStdid())) {
            throw new DuplicateStudentException("Student with ID " + student.getStdid() + " already exists.");
        }
        try {
            repository.save(student);
        } catch (DuplicateKeyException e) {
            throw new DuplicateStudentException("Mobile number or email is already used by another student.");
        }
        return student;
    }

    @Transactional
    public Student update(Student student) {
        if (!repository.existsById(student.getStdid())) {
            throw new StudentNotFoundException(student.getStdid());
        }
        try {
            repository.update(student);
        } catch (DuplicateKeyException e) {
            throw new DuplicateStudentException("Mobile number or email is already used by another student.");
        }
        return student;
    }

    @Transactional
    public void delete(int stdid) {
        if (repository.deleteById(stdid) == 0) {
            throw new StudentNotFoundException(stdid);
        }
    }
}
