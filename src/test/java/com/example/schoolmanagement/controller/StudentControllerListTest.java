package com.example.schoolmanagement.controller;

import com.example.schoolmanagement.controller.StudentController;
import com.example.schoolmanagement.dto.StudentResponse;
import com.example.schoolmanagement.exception.StudentNotFoundException;
import com.example.schoolmanagement.service.StudentService;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
class StudentControllerListTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentService studentService;

    private StudentResponse buildStudentResponse(String grade) {
        StudentResponse response = new StudentResponse();
        response.setId(UUID.randomUUID());
        response.setFirstName("John");
        response.setLastName("Doe");
        response.setEmail("john.doe@example.com");
        response.setGrade(grade);
        return response;
    }

    @Test
    @DisplayName("GET /api/v1/students with grade param returns 200 and matching students")
    void list_WithGradeParam_ReturnsStudentList() throws Exception {
        String grade = "10";
        StudentResponse student = buildStudentResponse(grade);
        List<StudentResponse> students = List.of(student);

        Mockito.when(studentService.listByGrade(eq(grade))).thenReturn(students);

        mockMvc.perform(get("/api/v1/students")
                        .param("grade", grade)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName").value("John"))
                .andExpect(jsonPath("$[0].lastName").value("Doe"))
                .andExpect(jsonPath("$[0].email").value("john.doe@example.com"))
                .andExpect(jsonPath("$[0].grade").value(grade));

        verify(studentService, times(1)).listByGrade(eq(grade));
    }

    @Test
    @DisplayName("GET /api/v1/students without grade param returns 200 and all students")
    void list_WithoutGradeParam_ReturnsAllStudents() throws Exception {
        StudentResponse student = buildStudentResponse("11");
        List<StudentResponse> students = List.of(student);

        Mockito.when(studentService.listAll()).thenReturn(students);

        mockMvc.perform(get("/api/v1/students")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName").value("John"))
                .andExpect(jsonPath("$[0].grade").value("11"));

        verify(studentService, times(1)).listAll();
    }

    @Test
    @DisplayName("GET /api/v1/students with grade param returns 200 and empty list")
    void list_withGradeParam_returnsEmptyList() throws Exception {
        String grade = "99";

        Mockito.when(studentService.listByGrade(eq(grade))).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/v1/students")
                        .param("grade", grade)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(studentService, times(1)).listByGrade(eq(grade));
    }

    @Test
    @DisplayName("GET /api/v1/students without grade param returns 200 and empty list")
    void list_withoutGradeParam_returnsEmptyList() throws Exception {
        Mockito.when(studentService.listAll()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/v1/students")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(studentService, times(1)).listAll();
    }

    @Test
    @DisplayName("GET /api/v1/students with grade param throws StudentNotFoundException returns 404")
    void list_withGradeParam_returns404() throws Exception {
        String grade = "5";

        Mockito.when(studentService.listByGrade(eq(grade)))
                .thenThrow(new StudentNotFoundException(UUID.randomUUID()));

        mockMvc.perform(get("/api/v1/students")
                        .param("grade", grade)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(studentService, times(1)).listByGrade(eq(grade));
    }
}