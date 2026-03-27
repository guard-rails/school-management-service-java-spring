package com.example.schoolmanagement.repository;

import com.example.schoolmanagement.domain.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudentRepository extends JpaRepository<Student, UUID> {

    Optional<Student> findByEmailIgnoreCase(String email);

    List<Student> findByGradeIgnoreCaseOrderByLastNameAscFirstNameAsc(String grade);
}
