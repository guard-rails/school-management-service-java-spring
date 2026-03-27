package com.example.schoolmanagement.service;

import com.example.schoolmanagement.domain.Student;
import com.example.schoolmanagement.dto.CreateStudentRequest;
import com.example.schoolmanagement.dto.StudentResponse;
import com.example.schoolmanagement.exception.DuplicateEmailException;
import com.example.schoolmanagement.exception.StudentNotFoundException;
import com.example.schoolmanagement.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    private UUID studentId;
    private Student persistedStudent;

    @BeforeEach
    void setUp() {
        studentId = UUID.randomUUID();
        persistedStudent = new Student();
        persistedStudent.setId(studentId);
        persistedStudent.setFirstName("Jane");
        persistedStudent.setLastName("Doe");
        persistedStudent.setEmail("jane@school.edu");
        persistedStudent.setGrade("10");
    }

    @Test
    void getById_returnsStudent_whenFound() {
        when(studentRepository.findById(studentId)).thenReturn(Optional.of(persistedStudent));

        StudentResponse result = studentService.getById(studentId);

        assertThat(result.getId()).isEqualTo(studentId);
        assertThat(result.getEmail()).isEqualTo("jane@school.edu");
        assertThat(result.getGrade()).isEqualTo("10");
    }

    @Test
    void getById_throws_whenNotFound() {
        UUID missing = UUID.randomUUID();
        when(studentRepository.findById(missing)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.getById(missing))
                .isInstanceOf(StudentNotFoundException.class)
                .hasMessageContaining(missing.toString());
    }

    @Test
    void create_persistsAndReturnsStudent() {
        CreateStudentRequest request = new CreateStudentRequest();
        request.setFirstName("  Alice  ");
        request.setLastName(" Smith ");
        request.setEmail(" alice@school.edu ");
        request.setGrade(" 9 ");

        when(studentRepository.findByEmailIgnoreCase("alice@school.edu")).thenReturn(Optional.empty());
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> {
            Student s = invocation.getArgument(0);
            s.setId(UUID.randomUUID());
            return s;
        });

        StudentResponse result = studentService.create(request);

        assertThat(result.getFirstName()).isEqualTo("Alice");
        assertThat(result.getLastName()).isEqualTo("Smith");
        assertThat(result.getEmail()).isEqualTo("alice@school.edu");
        assertThat(result.getGrade()).isEqualTo("9");
        verify(studentRepository).save(any(Student.class));
    }

    @Test
    void create_throws_whenEmailAlreadyUsed() {
        CreateStudentRequest request = new CreateStudentRequest();
        request.setFirstName("Bob");
        request.setLastName("Lee");
        request.setEmail("bob@school.edu");
        request.setGrade("11");

        when(studentRepository.findByEmailIgnoreCase("bob@school.edu")).thenReturn(Optional.of(new Student()));

        assertThatThrownBy(() -> studentService.create(request))
                .isInstanceOf(DuplicateEmailException.class)
                .hasMessageContaining("bob@school.edu");

        verify(studentRepository, never()).save(any());
    }

    @Test
    void update_modifiesExistingStudent() {
        CreateStudentRequest request = new CreateStudentRequest();
        request.setFirstName("Janet");
        request.setLastName("Doe");
        request.setEmail("janet@school.edu");
        request.setGrade("11");

        when(studentRepository.findById(studentId)).thenReturn(Optional.of(persistedStudent));
        when(studentRepository.findByEmailIgnoreCase("janet@school.edu")).thenReturn(Optional.empty());
        when(studentRepository.save(persistedStudent)).thenReturn(persistedStudent);

        StudentResponse result = studentService.update(studentId, request);

        assertThat(result.getFirstName()).isEqualTo("Janet");
        assertThat(result.getEmail()).isEqualTo("janet@school.edu");
        verify(studentRepository).save(persistedStudent);
    }

    @Test
    void update_throws_whenStudentMissing() {
        UUID missing = UUID.randomUUID();
        when(studentRepository.findById(missing)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.update(missing, newRequest()))
                .isInstanceOf(StudentNotFoundException.class);
    }

    @Test
    void update_throws_whenEmailBelongsToAnotherStudent() {
        UUID otherId = UUID.randomUUID();
        Student other = new Student();
        other.setId(otherId);

        CreateStudentRequest request = newRequest();
        request.setEmail("taken@school.edu");

        when(studentRepository.findById(studentId)).thenReturn(Optional.of(persistedStudent));
        when(studentRepository.findByEmailIgnoreCase("taken@school.edu")).thenReturn(Optional.of(other));

        assertThatThrownBy(() -> studentService.update(studentId, request))
                .isInstanceOf(DuplicateEmailException.class);

        verify(studentRepository, never()).save(any());
    }

    @Test
    void delete_removes_whenExists() {
        when(studentRepository.existsById(studentId)).thenReturn(true);

        studentService.delete(studentId);

        verify(studentRepository).deleteById(studentId);
    }

    @Test
    void delete_throws_whenMissing() {
        UUID missing = UUID.randomUUID();
        when(studentRepository.existsById(missing)).thenReturn(false);

        assertThatThrownBy(() -> studentService.delete(missing))
                .isInstanceOf(StudentNotFoundException.class);

        verify(studentRepository, never()).deleteById(any());
    }

    @Test
    void listAll_mapsAllStudents() {
        when(studentRepository.findAll()).thenReturn(List.of(persistedStudent));

        List<StudentResponse> result = studentService.listAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(studentId);
    }

    @Test
    void listByGrade_delegatesToRepository() {
        when(studentRepository.findByGradeIgnoreCaseOrderByLastNameAscFirstNameAsc("10"))
                .thenReturn(List.of(persistedStudent));

        List<StudentResponse> result = studentService.listByGrade("10");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getGrade()).isEqualTo("10");
    }

    private static CreateStudentRequest newRequest() {
        CreateStudentRequest r = new CreateStudentRequest();
        r.setFirstName("X");
        r.setLastName("Y");
        r.setEmail("x@y.com");
        r.setGrade("1");
        return r;
    }
}
