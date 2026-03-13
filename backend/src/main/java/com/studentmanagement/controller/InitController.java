package com.studentmanagement.controller;

import com.studentmanagement.entity.Role;
import com.studentmanagement.entity.Student;
import com.studentmanagement.entity.User;
import com.studentmanagement.repository.StudentRepository;
import com.studentmanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/init")
@CrossOrigin(origins = "*")
public class InitController {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @PostMapping
    public ResponseEntity<Map<String, Object>> initializeData() {
        Map<String, Object> response = new HashMap<>();
        
        // Delete existing users and recreate (for fresh initialization)
        userRepository.deleteAll();
        
        // Create default admin user
        User admin = new User();
        admin.setUsername("Pavitthiran");
        admin.setPassword("P6374520560#p");
        admin.setRole(Role.ADMIN);
        userRepository.save(admin);
        response.put("adminCreated", true);
        
        // Create sample students if none exist
        if (studentRepository.count() == 0) {
            Student student1 = new Student();
            student1.setStudentId("STU001");
            student1.setName("John Doe");
            student1.setEmail("john.doe@example.com");
            student1.setCourse("Computer Science");
            student1.setPhoneNumber("1234567890");
            studentRepository.save(student1);
            
            Student student2 = new Student();
            student2.setStudentId("STU002");
            student2.setName("Jane Smith");
            student2.setEmail("jane.smith@example.com");
            student2.setCourse("Information Technology");
            student2.setPhoneNumber("9876543210");
            studentRepository.save(student2);
            
            // Create user for student1
            User studentUser = new User();
            studentUser.setUsername("johndoe");
            studentUser.setPassword("student123");
            studentUser.setRole(Role.STUDENT);
            studentUser.setStudentId("STU001");
            userRepository.save(studentUser);
            
            response.put("studentsCreated", true);
            response.put("message", "Sample data created successfully");
        } else {
            response.put("studentsCreated", false);
            response.put("message", "Data already exists");
        }
        
        return ResponseEntity.ok(response);
    }
}
