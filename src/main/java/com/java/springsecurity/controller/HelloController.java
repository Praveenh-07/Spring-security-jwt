package com.java.springsecurity.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.java.springsecurity.model.Student;

import jakarta.servlet.http.HttpServlet;

@RestController
public class HelloController {
	
	private List<Student> students=new ArrayList<>(List.of(
			new Student(1, "a", 33),
			new Student(2, "b", 57)
			)
			);
	

	
	@GetMapping("/studentsa")
	public List<Student> getAllStudents(){
		return students;
	}
	
	@PostMapping("/addstudenta")
	public Student addNewStudent(@RequestBody Student student) {
		students.add(student);
		return student;
	}
}
