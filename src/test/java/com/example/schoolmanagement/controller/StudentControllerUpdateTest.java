package com.example.schoolmanagement.controller;

import com.example.schoolmanagement.dto.CreateStudentRequest;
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

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StudentController.class)
class StudentControllerUpdateTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentService studentService;

    private static final UUID STUDENT_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    private String buildValidRequestBody() {
        return "{\"firstName\":\"John\",\"lastName\":\"Doe\",\"email\":\"john.doe@example.com\",\"grade\":\"A\"}";
    }

    private StudentResponse buildMockResponse() {
        StudentResponse response = new StudentResponse();
        response.setId(STUDENT_ID);
        response.setFirstName("John");
        response.setLastName("Doe");
        response.setEmail("john.doe@example.com");
        response.setGrade("A");
        return response;
    }

    @Test
    @DisplayName("PUT returns 200 when student is updated successfully")
    void update_ValidRequest_Returns200() throws Exception {
        StudentResponse mockResponse = buildMockResponse();

        Mockito.when(studentService.update(eq(STUDENT_ID), any(CreateStudentRequest.class)))
                .thenReturn(mockResponse);

        mockMvc.perform(put("/api/v1/students/{id}", STUDENT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildValidRequestBody()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(STUDENT_ID.toString()))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.email").value("john.doe@example.com"))
                .andExpect(jsonPath("$.grade").value("A"));

        verify(studentService, times(1)).update(eq(STUDENT_ID), any(CreateStudentRequest.class));
    }

    @Test
    @DisplayName("PUT returns 404 when student is not found")
    void update_StudentNotFound_Returns404() throws Exception {
        Mockito.when(studentService.update(eq(STUDENT_ID), any(CreateStudentRequest.class)))
                .thenThrow(new StudentNotFoundException(STUDENT_ID));

        mockMvc.perform(put("/api/v1/students/{id}", STUDENT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildValidRequestBody()))
                .andExpect(status().isNotFound());

        verify(studentService, times(1)).update(eq(STUDENT_ID), any(CreateStudentRequest.class));
    }

    @Test
    @DisplayName("PUT returns 400 when firstName is blank")
    void update_BlankFirstName_Returns400() throws Exception {
        String requestBody = "{\"firstName\":\"\",\"lastName\":\"Doe\",\"email\":\"john.doe@example.com\",\"grade\":\"A\"}";

        mockMvc.perform(put("/api/v1/students/{id}", STUDENT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT returns 400 when lastName is blank")
    void update_BlankLastName_Returns400() throws Exception {
        String requestBody = "{\"firstName\":\"John\",\"lastName\":\"\",\"email\":\"john.doe@example.com\",\"grade\":\"A\"}";

        mockMvc.perform(put("/api/v1/students/{id}", STUDENT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT returns 400 when email is blank")
    void update_BlankEmail_Returns400() throws Exception {
        String requestBody = "{\"firstName\":\"John\",\"lastName\":\"Doe\",\"email\":\"\",\"grade\":\"A\"}";

        mockMvc.perform(put("/api/v1/students/{id}", STUDENT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT returns 400 when email format is invalid")
    void update_InvalidEmailFormat_Returns400() throws Exception {
        String requestBody = "{\"firstName\":\"John\",\"lastName\":\"Doe\",\"email\":\"not-an-email\",\"grade\":\"A\"}";

        mockMvc.perform(put("/api/v1/students/{id}", STUDENT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT returns 400 when grade is blank")
    void update_BlankGrade_Returns400() throws Exception {
        String requestBody = "{\"firstName\":\"John\",\"lastName\":\"Doe\",\"email\":\"john.doe@example.com\",\"grade\":\"\"}";

        mockMvc.perform(put("/api/v1/students/{id}", STUDENT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT returns 400 when id path variable is invalid type")
    void update_InvalidIdType_Returns400() throws Exception {
        mockMvc.perform(put("/api/v1/students/{id}", "not-a-valid-uuid")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildValidRequestBody()))
                .andExpect(status().isBadRequest());
    }
}