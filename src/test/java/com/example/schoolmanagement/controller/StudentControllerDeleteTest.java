package com.example.schoolmanagement.controller;

import com.example.schoolmanagement.exception.StudentNotFoundException;
import com.example.schoolmanagement.service.StudentService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StudentController.class)
class StudentControllerDeleteTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentService studentService;

    @Test
    @DisplayName("DELETE /api/v1/students/{id} returns 204 when student is successfully deleted")
    void delete_ValidId_Returns204() throws Exception {
        UUID id = UUID.randomUUID();
        doNothing().when(studentService).delete(eq(id));

        mockMvc.perform(delete("/api/v1/students/{id}", id))
                .andExpect(status().isNoContent());

        verify(studentService, times(1)).delete(eq(id));
    }

    @Test
    @DisplayName("DELETE /api/v1/students/{id} returns 404 when student is not found")
    void delete_StudentNotFound_Returns404() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new StudentNotFoundException(id))
                .when(studentService).delete(eq(id));

        mockMvc.perform(delete("/api/v1/students/{id}", id))
                .andExpect(status().isNotFound());

        verify(studentService, times(1)).delete(eq(id));
    }

    @Test
    @DisplayName("DELETE /api/v1/students/{id} returns 400 when id type is mismatched")
    void delete_InvalidIdFormat_Returns400() throws Exception {
        mockMvc.perform(delete("/api/v1/students/{id}", "not-a-valid-uuid"))
                .andExpect(status().isBadRequest());

        Mockito.verifyNoInteractions(studentService);
    }
}