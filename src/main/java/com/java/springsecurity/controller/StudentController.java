package com.java.springsecurity.controller;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.java.springsecurity.model.Student;
import com.java.springsecurity.service.StudentService;

import java.util.ArrayList;
import java.util.List;

@RestController
public class StudentController {
	
	@Autowired
	private StudentService service;


    @GetMapping("/students")
    public List<Student> getStudents() {
        return service.getAllStudent();
    }

    @GetMapping("/csrf-token")
    public CsrfToken getCsrfToken(HttpServletRequest request) {
        return (CsrfToken) request.getAttribute("_csrf");

    }


    @PostMapping("/students")
    public Student addStudent(@RequestBody Student student) {
        return service.addStudent(student);
    }

}