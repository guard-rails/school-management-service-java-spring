package com.example.schoolmanagement.controller;

import com.example.schoolmanagement.domain.Student;
import com.example.schoolmanagement.dto.CreateStudentRequest;
import com.example.schoolmanagement.repository.StudentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Transactional
class StudentControllerUpdateIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("school_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "update");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void setUp() {
        studentRepository.deleteAll();
    }

    private UUID seedStudent(String firstName, String lastName, String email, String grade) {
        Student student = new Student();
        student.setFirstName(firstName);
        student.setLastName(lastName);
        student.setEmail(email);
        student.setGrade(grade);
        Student saved = studentRepository.saveAndFlush(student);
        return saved.getId();
    }

    private CreateStudentRequest buildValidRequest(String firstName, String lastName, String email, String grade) {
        CreateStudentRequest request = new CreateStudentRequest();
        request.setFirstName(firstName);
        request.setLastName(lastName);
        request.setEmail(email);
        request.setGrade(grade);
        return request;
    }

    @Test
    @DisplayName("PUT with valid id and valid body updates student and returns 200")
    void update_validRequest_returnsOk() throws Exception {
        UUID id = seedStudent("Alice", "Smith", "alice@example.com", "A");

        CreateStudentRequest request = buildValidRequest("Bob", "Jones", "bob@example.com", "B");
        String body = objectMapper.writeValueAsString(request);

        MvcResult result = mockMvc.perform(put("/api/v1/students/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.firstName").value("Bob"))
                .andExpect(jsonPath("$.lastName").value("Jones"))
                .andExpect(jsonPath("$.email").value("bob@example.com"))
                .andExpect(jsonPath("$.grade").value("B"))
                .andReturn();

        Student persisted = studentRepository.findById(id).orElseThrow();
        assertThat(persisted.getFirstName().trim()).isEqualTo("Bob");
        assertThat(persisted.getLastName().trim()).isEqualTo("Jones");
        assertThat(persisted.getGrade().trim()).isEqualTo("B");
    }

    @Test
    @DisplayName("PUT with valid id updates all fields and persists changes to database")
    void update_allFieldsChanged_persistsToDatabase() throws Exception {
        UUID id = seedStudent("OldFirst", "OldLast", "old@example.com", "C");

        CreateStudentRequest request = buildValidRequest("NewFirst", "NewLast", "new@example.com", "A+");
        String body = objectMapper.writeValueAsString(request);

        mockMvc.perform(put("/api/v1/students/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        Student persisted = studentRepository.findById(id).orElseThrow();
        assertThat(persisted.getFirstName().trim()).isEqualTo("NewFirst");
        assertThat(persisted.getLastName().trim()).isEqualTo("NewLast");
        assertThat(persisted.getGrade().trim()).isEqualTo("A+");
    }

    @Test
    @DisplayName("PUT with non-existent id returns 404")
    void update_nonExistentId_returnsNotFound() throws Exception {
        UUID nonExistentId = UUID.randomUUID();
        CreateStudentRequest request = buildValidRequest("Alice", "Smith", "alice@example.com", "A");
        String body = objectMapper.writeValueAsString(request);

        mockMvc.perform(put("/api/v1/students/{id}", nonExistentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT with blank firstName returns 400 due to validation failure")
    void update_blankFirstName_returnsBadRequest() throws Exception {
        UUID id = seedStudent("Alice", "Smith", "alice@example.com", "A");

        CreateStudentRequest request = buildValidRequest("", "Smith", "alice@example.com", "A");
        String body = objectMapper.writeValueAsString(request);

        mockMvc.perform(put("/api/v1/students/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT with blank lastName returns 400 due to validation failure")
    void update_blankLastName_returnsBadRequest() throws Exception {
        UUID id = seedStudent("Alice", "Smith", "alice@example.com", "A");

        CreateStudentRequest request = buildValidRequest("Alice", "", "alice@example.com", "A");
        String body = objectMapper.writeValueAsString(request);

        mockMvc.perform(put("/api/v1/students/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT with invalid email format returns 400 due to validation failure")
    void update_invalidEmail_returnsBadRequest() throws Exception {
        UUID id = seedStudent("Alice", "Smith", "alice@example.com", "A");

        CreateStudentRequest request = buildValidRequest("Alice", "Smith", "not-an-email", "A");
        String body = objectMapper.writeValueAsString(request);

        mockMvc.perform(put("/api/v1/students/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT with blank grade returns 400 due to validation failure")
    void update_blankGrade_returnsBadRequest() throws Exception {
        UUID id = seedStudent("Alice", "Smith", "alice@example.com", "A");

        CreateStudentRequest request = buildValidRequest("Alice", "Smith", "alice@example.com", "");
        String body = objectMapper.writeValueAsString(request);

        mockMvc.perform(put("/api/v1/students/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT with invalid UUID path variable returns 400 due to type mismatch")
    void update_invalidUuidPathVariable_returnsBadRequest() throws Exception {
        CreateStudentRequest request = buildValidRequest("Alice", "Smith", "alice@example.com", "A");
        String body = objectMapper.writeValueAsString(request);

        mockMvc.perform(put("/api/v1/students/{id}", "not-a-valid-uuid")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT with null firstName returns 400 due to NotBlank validation")
    void update_nullFirstName_returnsBadRequest() throws Exception {
        UUID id = seedStudent("Alice", "Smith", "alice@example.com", "A");

        CreateStudentRequest request = new CreateStudentRequest();
        request.setFirstName(null);
        request.setLastName("Smith");
        request.setEmail("alice@example.com");
        request.setGrade("A");
        String body = objectMapper.writeValueAsString(request);

        mockMvc.perform(put("/api/v1/students/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT with null email returns 400 due to NotBlank validation")
    void update_nullEmail_returnsBadRequest() throws Exception {
        UUID id = seedStudent("Alice", "Smith", "alice@example.com", "A");

        CreateStudentRequest request = new CreateStudentRequest();
        request.setFirstName("Alice");
        request.setLastName("Smith");
        request.setEmail(null);
        request.setGrade("A");
        String body = objectMapper.writeValueAsString(request);

        mockMvc.perform(put("/api/v1/students/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT response body contains all expected fields after successful update")
    void update_validData_responseContainsAllFields() throws Exception {
        UUID id = seedStudent("Jane", "Doe", "jane@example.com", "B");

        CreateStudentRequest request = buildValidRequest("John", "Doe", "john@example.com", "A");
        String body = objectMapper.writeValueAsString(request);

        mockMvc.perform(put("/api/v1/students/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.email").exists())
                .andExpect(jsonPath("$.grade").value("A"));
    }
}