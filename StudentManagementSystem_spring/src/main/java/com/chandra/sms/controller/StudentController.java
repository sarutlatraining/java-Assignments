package com.chandra.sms.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.chandra.sms.exception.DuplicateStudentException;
import com.chandra.sms.exception.StudentNotFoundException;
import com.chandra.sms.model.Student;
import com.chandra.sms.service.StudentService;

import jakarta.validation.Valid;

@Controller
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/students";
    }

    @GetMapping("/students")
    public String list(Model model) {
        List<Student> students = service.getAll();
        model.addAttribute("students", students);
        model.addAttribute("classAverage", service.classAverage(students));
        model.addAttribute("maxTotal", Student.MAX_TOTAL);
        return "students";
    }

    @GetMapping("/students/new")
    public String addForm(Model model) {
        model.addAttribute("student", new Student());
        model.addAttribute("editing", false);
        return "student-form";
    }

    @PostMapping("/students")
    public String add(@Valid @ModelAttribute("student") Student student, BindingResult result,
                      Model model, RedirectAttributes redirect) {
        model.addAttribute("editing", false);
        if (result.hasErrors()) {
            return "student-form";
        }
        try {
            service.add(student);
        } catch (DuplicateStudentException e) {
            model.addAttribute("error", e.getMessage());
            return "student-form";
        }
        redirect.addFlashAttribute("message", "Student " + student.getStdname() + " added successfully.");
        return "redirect:/students";
    }

    @GetMapping("/students/{id}/edit")
    public String editForm(@PathVariable int id, Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("student", service.getById(id));
        } catch (StudentNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/students";
        }
        model.addAttribute("editing", true);
        return "student-form";
    }

    @PostMapping("/students/{id}")
    public String update(@PathVariable int id, @Valid @ModelAttribute("student") Student student,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        student.setStdid(id);
        model.addAttribute("editing", true);
        if (result.hasErrors()) {
            return "student-form";
        }
        try {
            service.update(student);
        } catch (DuplicateStudentException | StudentNotFoundException e) {
            model.addAttribute("error", e.getMessage());
            return "student-form";
        }
        redirect.addFlashAttribute("message", "Student " + student.getStdname() + " updated successfully.");
        return "redirect:/students";
    }

    @PostMapping("/students/{id}/delete")
    public String delete(@PathVariable int id, RedirectAttributes redirect) {
        try {
            service.delete(id);
            redirect.addFlashAttribute("message", "Student " + id + " deleted.");
        } catch (StudentNotFoundException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/students";
    }
}
