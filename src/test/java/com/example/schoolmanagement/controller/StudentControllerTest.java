package com.example.schoolmanagement.controller;

import com.example.schoolmanagement.dto.CreateStudentRequest;
import com.example.schoolmanagement.dto.StudentResponse;
import com.example.schoolmanagement.exception.StudentNotFoundException;
import com.example.schoolmanagement.service.StudentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = StudentController.class)
@Import(GlobalExceptionHandler.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private StudentService studentService;

    @Test
    void list_returnsOk_andBody() throws Exception {
        UUID id = UUID.randomUUID();
        StudentResponse row = new StudentResponse(id, "A", "B", "a@b.com", "5");
        when(studentService.listAll()).thenReturn(List.of(row));

        mockMvc.perform(get("/api/v1/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("a@b.com"))
                .andExpect(jsonPath("$[0].grade").value("5"));

        verify(studentService).listAll();
    }

    @Test
    void list_withGrade_callsListByGrade() throws Exception {
        when(studentService.listByGrade("10")).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/students").param("grade", "10"))
                .andExpect(status().isOk());

        verify(studentService).listByGrade("10");
    }

    @Test
    void getById_returnsStudent() throws Exception {
        UUID id = UUID.randomUUID();
        StudentResponse row = new StudentResponse(id, "C", "D", "c@d.com", "7");
        when(studentService.getById(id)).thenReturn(row);

        mockMvc.perform(get("/api/v1/students/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("C"))
                .andExpect(jsonPath("$.lastName").value("D"));
    }

    @Test
    void getById_returns404_whenNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(studentService.getById(id)).thenThrow(new StudentNotFoundException(id));

        mockMvc.perform(get("/api/v1/students/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void create_returns201() throws Exception {
        CreateStudentRequest body = new CreateStudentRequest();
        body.setFirstName("E");
        body.setLastName("F");
        body.setEmail("e@f.com");
        body.setGrade("8");

        UUID id = UUID.randomUUID();
        StudentResponse created = new StudentResponse(id, "E", "F", "e@f.com", "8");
        when(studentService.create(any(CreateStudentRequest.class))).thenReturn(created);

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.email").value("e@f.com"));
    }

    @Test
    void create_returns400_whenInvalid() throws Exception {
        CreateStudentRequest body = new CreateStudentRequest();
        body.setFirstName("");
        body.setLastName("X");
        body.setEmail("not-an-email");
        body.setGrade("1");

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void update_returns200() throws Exception {
        UUID id = UUID.randomUUID();
        CreateStudentRequest body = new CreateStudentRequest();
        body.setFirstName("G");
        body.setLastName("H");
        body.setEmail("g@h.com");
        body.setGrade("12");

        StudentResponse updated = new StudentResponse(id, "G", "H", "g@h.com", "12");
        when(studentService.update(eq(id), any(CreateStudentRequest.class))).thenReturn(updated);

        mockMvc.perform(put("/api/v1/students/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grade").value("12"));
    }

    @Test
    void delete_returns204() throws Exception {
        UUID id = UUID.randomUUID();
        doNothing().when(studentService).delete(id);

        mockMvc.perform(delete("/api/v1/students/{id}", id))
                .andExpect(status().isNoContent());

        verify(studentService).delete(id);
    }
}
