package com.studentmanagement.service;

import com.studentmanagement.dto.StudentRequestDTO;
import com.studentmanagement.dto.StudentResponseDTO;
import com.studentmanagement.entity.Student;
import com.studentmanagement.exception.ResourceNotFoundException;
import com.studentmanagement.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class StudentService {

    private static final Logger logger = LoggerFactory.getLogger(StudentService.class);

    @Autowired
    private StudentRepository studentRepository;

    // Create a new student from DTO
    public StudentResponseDTO createStudent(StudentRequestDTO dto) {
        logger.info("Creating new student with email: {}", dto.getEmail());

        Student student = new Student();
        student.setName(dto.getName());
        student.setEmail(dto.getEmail());
        student.setCourse(dto.getCourse());
        student.setPhoneNumber(dto.getPhoneNumber());
        student.setStudentId(generateStudentId());

        Student saved = studentRepository.save(student);
        logger.info("Student created with ID: {}", saved.getStudentId());

        return mapToDTO(saved);
    }

    // Get all students with pagination
    public Page<StudentResponseDTO> getAllStudents(Pageable pageable) {
        logger.info("Fetching students with page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());
        return studentRepository.findAll(pageable)
                .map(this::mapToDTO);
    }

    // Get all students (non-paginated)
    public List<StudentResponseDTO> getAllStudentsList() {
        logger.info("Fetching all students");
        return studentRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // Get student by ID
    public StudentResponseDTO getStudentById(Long id) {
        logger.info("Fetching student with ID: {}", id);
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", id));
        return mapToDTO(student);
    }

    // Get student by student ID
    public StudentResponseDTO getStudentByStudentId(String studentId) {
        logger.info("Fetching student with student ID: {}", studentId);
        Student student = studentRepository.findByStudentId(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "studentId", studentId));
        return mapToDTO(student);
    }

    // Get student by email
    public StudentResponseDTO getStudentByEmail(String email) {
        logger.info("Fetching student with email: {}", email);
        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "email", email));
        return mapToDTO(student);
    }

    // Update student
    public StudentResponseDTO updateStudent(Long id, StudentRequestDTO dto) {
        logger.info("Updating student with ID: {}", id);

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "id", id));

        student.setName(dto.getName());
        student.setEmail(dto.getEmail());
        student.setCourse(dto.getCourse());
        student.setPhoneNumber(dto.getPhoneNumber());

        Student updated = studentRepository.save(student);
        logger.info("Student updated successfully: {}", updated.getStudentId());

        return mapToDTO(updated);
    }

    // Update student by email (for student profile update)
    public StudentResponseDTO updateStudentByEmail(String email, StudentRequestDTO dto) {
        logger.info("Updating student profile for email: {}", email);

        Optional<Student> existingStudent = studentRepository.findByEmail(email);

        if (existingStudent.isPresent()) {
            // Update existing student
            Student student = existingStudent.get();
            student.setName(dto.getName());
            student.setEmail(dto.getEmail());
            student.setCourse(dto.getCourse());
            student.setPhoneNumber(dto.getPhoneNumber());

            Student updated = studentRepository.save(student);
            logger.info("Student profile updated for email: {}", email);
            return mapToDTO(updated);
        } else {
            // Create new student
            Student student = new Student();
            student.setName(dto.getName());
            student.setEmail(dto.getEmail());
            student.setCourse(dto.getCourse());
            student.setPhoneNumber(dto.getPhoneNumber());
            student.setStudentId(generateStudentId());

            Student saved = studentRepository.save(student);
            logger.info("New student profile created for email: {}", email);
            return mapToDTO(saved);
        }
    }

    // Delete student
    public void deleteStudent(Long id) {
        logger.info("Deleting student with ID: {}", id);

        if (!studentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Student", "id", id);
        }

        studentRepository.deleteById(id);
        logger.info("Student deleted successfully with ID: {}", id);
    }

    public boolean existsByStudentId(String studentId) {
        return studentRepository.existsByStudentId(studentId);
    }

    public boolean existsByEmail(String email) {
        return studentRepository.existsByEmail(email);
    }

    public long getStudentCount() {
        return studentRepository.count();
    }

    public String generateStudentId() {
        long count = studentRepository.count();
        return String.format("STU%03d", count + 1);
    }

    // Map entity to DTO
    private StudentResponseDTO mapToDTO(Student student) {
        StudentResponseDTO dto = new StudentResponseDTO();
        dto.setId(student.getId());
        dto.setStudentId(student.getStudentId());
        dto.setName(student.getName());
        dto.setEmail(student.getEmail());
        dto.setCourse(student.getCourse());
        dto.setPhoneNumber(student.getPhoneNumber());
        return dto;
    }
}
