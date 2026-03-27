package com.example.schoolmanagement.service;

import com.example.schoolmanagement.domain.Student;
import com.example.schoolmanagement.dto.CreateStudentRequest;
import com.example.schoolmanagement.dto.StudentResponse;
import com.example.schoolmanagement.exception.DuplicateEmailException;
import com.example.schoolmanagement.exception.StudentNotFoundException;
import com.example.schoolmanagement.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> listAll() {
        return studentRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> listByGrade(String grade) {
        return studentRepository.findByGradeIgnoreCaseOrderByLastNameAscFirstNameAsc(grade).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse getById(UUID id) {
        return studentRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new StudentNotFoundException(id));
    }

    @Transactional
    public StudentResponse create(CreateStudentRequest request) {
        String email = request.getEmail().trim();
        if (studentRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new DuplicateEmailException(email);
        }
        Student student = new Student();
        student.setFirstName(request.getFirstName().trim());
        student.setLastName(request.getLastName().trim());
        student.setEmail(email);
        student.setGrade(request.getGrade().trim());
        return toResponse(studentRepository.save(student));
    }

    @Transactional
    public StudentResponse update(UUID id, CreateStudentRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
        String email = request.getEmail().trim();
        studentRepository.findByEmailIgnoreCase(email)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new DuplicateEmailException(email);
                });
        student.setFirstName(request.getFirstName().trim());
        student.setLastName(request.getLastName().trim());
        student.setEmail(email);
        student.setGrade(request.getGrade().trim());
        return toResponse(studentRepository.save(student));
    }

    @Transactional
    public void delete(UUID id) {
        if (!studentRepository.existsById(id)) {
            throw new StudentNotFoundException(id);
        }
        studentRepository.deleteById(id);
    }

    private StudentResponse toResponse(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getEmail(),
                student.getGrade());
    }
}
