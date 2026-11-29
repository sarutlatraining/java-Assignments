package com.chandra.sms.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Validator;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chandra.sms.model.Student;
import com.chandra.sms.service.StudentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/students")
public class StudentRestController {

    private final StudentService service;
    private final Validator validator;

    public StudentRestController(StudentService service, Validator validator) {
        this.service = service;
        this.validator = validator;
    }

    @GetMapping
    public List<Student> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Student getOne(@PathVariable int id) {
        return service.getById(id);
    }

    @PostMapping
    public ResponseEntity<Student> add(@Valid @RequestBody Student student) {
        Student saved = service.add(student);
        return ResponseEntity.created(URI.create("/api/students/" + saved.getStdid())).body(saved);
    }

    @PutMapping("/{id}")
    public Student update(@PathVariable int id, @RequestBody Student student) throws BindException {
        student.setStdid(id);
        BindingResult result = new BeanPropertyBindingResult(student, "student");
        validator.validate(student, result);
        if (result.hasErrors()) {
            throw new BindException(result);
        }
        return service.update(student);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
