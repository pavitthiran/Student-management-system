package com.studentmanagement;

import com.studentmanagement.entity.Role;
import com.studentmanagement.entity.Student;
import com.studentmanagement.entity.User;
import com.studentmanagement.repository.StudentRepository;
import com.studentmanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) throws Exception {
        // Create default admin user if not exists
        if (!userRepository.findByEmail("pavitthiranrock@gmail.com").isPresent()) {
            User admin = new User();
            admin.setEmail("pavitthiranrock@gmail.com");
            admin.setPassword(passwordEncoder.encode("pavitthiran")); // BCrypt encrypted
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
            System.out.println("Default admin user created: pavitthiranrock@gmail.com / pavitthiran (BCrypt encrypted)");
        }
        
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
            
            // Create user for student1 - linked by email
            User studentUser = new User();
            studentUser.setEmail("john.doe@example.com");
            studentUser.setPassword(passwordEncoder.encode("student123")); // BCrypt encrypted
            studentUser.setRole(Role.STUDENT);
            studentUser.setStudentId("STU001");
            userRepository.save(studentUser);
            
            System.out.println("Sample students created");
        }
    }
}
