package com.studentmanagement.controller;

import com.studentmanagement.dto.StudentRequestDTO;
import com.studentmanagement.dto.StudentResponseDTO;
import com.studentmanagement.entity.User;
import com.studentmanagement.repository.UserRepository;
import com.studentmanagement.service.StudentService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class StudentController {

    private static final Logger logger = LoggerFactory.getLogger(StudentController.class);

    @Autowired
    private StudentService studentService;

    @Autowired
    private UserRepository userRepository;

    private boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : null;
    }

    // ============ ADMIN ENDPOINTS ============

    // Get all students with pagination (Admin only) - /api/admin/students?page=0&size=10
    @GetMapping("/admin/students")
    public ResponseEntity<Page<StudentResponseDTO>> getAllStudents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (!isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        Pageable pageable = PageRequest.of(page, size);
        Page<StudentResponseDTO> students = studentService.getAllStudents(pageable);
        return ResponseEntity.ok(students);
    }

    // Add student (Admin only) - /api/admin/students/add
    @PostMapping("/admin/students/add")
    public ResponseEntity<StudentResponseDTO> addStudent(@Valid @RequestBody StudentRequestDTO dto) {
        if (!isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        // Check if email already exists
        if (studentService.existsByEmail(dto.getEmail())) {
            return ResponseEntity.badRequest().build();
        }

        // Create student (service generates student ID automatically)
        StudentResponseDTO savedStudent = studentService.createStudent(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedStudent);
    }

    // Update student (Admin only) - /api/admin/students/update/{id}
    @PutMapping("/admin/students/update/{id}")
    public ResponseEntity<StudentResponseDTO> updateStudentByAdmin(
            @PathVariable Long id,
            @Valid @RequestBody StudentRequestDTO dto) {

        if (!isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        StudentResponseDTO updatedStudent = studentService.updateStudent(id, dto);
        return ResponseEntity.ok(updatedStudent);
    }

    // Delete student (Admin only) - /api/admin/students/delete/{id}
    @DeleteMapping("/admin/students/delete/{id}")
    public ResponseEntity<Void> deleteStudentByAdmin(@PathVariable Long id) {
        if (!isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

    // Get student by ID (Admin only)
    @GetMapping("/admin/students/{id}")
    public ResponseEntity<StudentResponseDTO> getStudentById(@PathVariable Long id) {
        if (!isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        StudentResponseDTO student = studentService.getStudentById(id);
        return ResponseEntity.ok(student);
    }

    // ============ STUDENT ENDPOINTS ============

    // Update student profile - POST /api/update
    @PostMapping("/update")
    public ResponseEntity<StudentResponseDTO> updateStudentProfile(@Valid @RequestBody StudentRequestDTO dto) {
        String email = getCurrentUsername();
        logger.info("Update profile called by user: {}", email);

        if (email == null) {
            logger.warn("No authenticated user found");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            logger.warn("User not found: {}", email);
            return ResponseEntity.notFound().build();
        }

        User user = userOpt.get();
        String existingStudentId = user.getStudentId();
        logger.info("User {} has student_id: {}", email, existingStudentId);

        // Use the service method to update/create by email
        StudentResponseDTO savedStudent = studentService.updateStudentByEmail(dto.getEmail(), dto);

        // Update users table with the student_id if not already set
        if (existingStudentId == null || existingStudentId.isEmpty()) {
            user.setStudentId(savedStudent.getStudentId());
            userRepository.save(user);
            logger.info("Updated users table with student_id: {}", savedStudent.getStudentId());
        }

        return ResponseEntity.ok(savedStudent);
    }

    // Get student profile - /api/student/profile
    @GetMapping("/student/profile")
    public ResponseEntity<StudentResponseDTO> getStudentProfile() {
        String email = getCurrentUsername();
        if (email == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        User user = userOpt.get();
        String studentId = user.getStudentId();

        if (studentId == null || studentId.isEmpty()) {
            // Try to find student by email
            try {
                StudentResponseDTO studentByEmail = studentService.getStudentByEmail(email);
                // Link the user with existing student profile
                user.setStudentId(studentByEmail.getStudentId());
                userRepository.save(user);
                return ResponseEntity.ok(studentByEmail);
            } catch (Exception e) {
                // Student hasn't created their profile yet
                return ResponseEntity.ok(null);
            }
        }

        try {
            StudentResponseDTO student = studentService.getStudentByStudentId(studentId);
            return ResponseEntity.ok(student);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
