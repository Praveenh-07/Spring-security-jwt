package com.java.springsecurity.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.java.springsecurity.model.Student;
import com.java.springsecurity.repository.StudentRepo;

@Service 
public class StudentService {
	
	@Autowired private StudentRepo repo; 
	
	public Student addStudent(Student student) 
	{ 
		return repo.save(student); 
		} 
	
	public List<Student> getAllStudent(){
		
		return repo.findAll();
		
		}
	}