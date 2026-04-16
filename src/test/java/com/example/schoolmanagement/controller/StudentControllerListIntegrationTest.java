package com.example.schoolmanagement.controller;

import com.example.schoolmanagement.domain.Student;
import com.example.schoolmanagement.repository.StudentRepository;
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
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Transactional
class StudentControllerListIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("schooldb")
            .withUsername("testuser")
            .withPassword("testpass");

    @DynamicPropertySource
    static void configureDataSource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "update");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void setUp() {
        studentRepository.deleteAll();
    }

    @Test
    @DisplayName("GET /api/v1/students without grade param returns all students with status 200")
    void list_noGradeParam_returnsAllStudents() throws Exception {
        Student student1 = new Student();
        student1.setFirstName("Alice");
        student1.setLastName("Smith");
        student1.setEmail("alice.smith@example.com");
        student1.setGrade("10A");
        studentRepository.saveAndFlush(student1);

        Student student2 = new Student();
        student2.setFirstName("Bob");
        student2.setLastName("Jones");
        student2.setEmail("bob.jones@example.com");
        student2.setGrade("11B");
        studentRepository.saveAndFlush(student2);

        mockMvc.perform(get("/api/v1/students")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].email", containsInAnyOrder("alice.smith@example.com", "bob.jones@example.com")));
    }

    @Test
    @DisplayName("GET /api/v1/students with grade param returns only students of that grade with status 200")
    void list_withGradeParam_returnsMatchingStudents() throws Exception {
        Student student1 = new Student();
        student1.setFirstName("Alice");
        student1.setLastName("Smith");
        student1.setEmail("alice.smith@example.com");
        student1.setGrade("10A");
        studentRepository.saveAndFlush(student1);

        Student student2 = new Student();
        student2.setFirstName("Bob");
        student2.setLastName("Jones");
        student2.setEmail("bob.jones@example.com");
        student2.setGrade("11B");
        studentRepository.saveAndFlush(student2);

        mockMvc.perform(get("/api/v1/students")
                        .param("grade", "10A")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].email", is("alice.smith@example.com")))
                .andExpect(jsonPath("$[0].grade", is("10A")));
    }

    @Test
    @DisplayName("GET /api/v1/students with grade param is case-insensitive and returns 200")
    void list_gradeParamCaseInsensitive_returnsMatchingStudents() throws Exception {
        Student student1 = new Student();
        student1.setFirstName("Carol");
        student1.setLastName("White");
        student1.setEmail("carol.white@example.com");
        student1.setGrade("10A");
        studentRepository.saveAndFlush(student1);

        Student student2 = new Student();
        student2.setFirstName("Dan");
        student2.setLastName("Brown");
        student2.setEmail("dan.brown@example.com");
        student2.setGrade("11B");
        studentRepository.saveAndFlush(student2);

        mockMvc.perform(get("/api/v1/students")
                        .param("grade", "10a")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].email", is("carol.white@example.com")));
    }

    @Test
    @DisplayName("GET /api/v1/students without grade param and no students in DB returns empty list with status 200")
    void list_noGradeParamNoStudents_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/v1/students")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("GET /api/v1/students with grade param that matches no students returns empty list with status 200")
    void list_gradeParamNoMatch_returnsEmptyList() throws Exception {
        Student student1 = new Student();
        student1.setFirstName("Eve");
        student1.setLastName("Adams");
        student1.setEmail("eve.adams@example.com");
        student1.setGrade("10A");
        studentRepository.saveAndFlush(student1);

        mockMvc.perform(get("/api/v1/students")
                        .param("grade", "99Z")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("GET /api/v1/students with grade param returns students sorted by lastName then firstName ascending")
    void list_withGradeParam_returnsSortedByLastNameThenFirstName() throws Exception {
        Student student1 = new Student();
        student1.setFirstName("Zelda");
        student1.setLastName("Anderson");
        student1.setEmail("zelda.anderson@example.com");
        student1.setGrade("10A");
        studentRepository.saveAndFlush(student1);

        Student student2 = new Student();
        student2.setFirstName("Aaron");
        student2.setLastName("Anderson");
        student2.setEmail("aaron.anderson@example.com");
        student2.setGrade("10A");
        studentRepository.saveAndFlush(student2);

        Student student3 = new Student();
        student3.setFirstName("Martha");
        student3.setLastName("Beckett");
        student3.setEmail("martha.beckett@example.com");
        student3.setGrade("10A");
        studentRepository.saveAndFlush(student3);

        mockMvc.perform(get("/api/v1/students")
                        .param("grade", "10A")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].email", is("aaron.anderson@example.com")))
                .andExpect(jsonPath("$[1].email", is("zelda.anderson@example.com")))
                .andExpect(jsonPath("$[2].email", is("martha.beckett@example.com")));
    }

    @Test
    @DisplayName("GET /api/v1/students returns response with all expected fields in each student entry")
    void list_withStudents_returnsExpectedFields() throws Exception {
        Student student = new Student();
        student.setFirstName("Frank");
        student.setLastName("Miller");
        student.setEmail("frank.miller@example.com");
        student.setGrade("12C");
        studentRepository.saveAndFlush(student);

        mockMvc.perform(get("/api/v1/students")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id", notNullValue()))
                .andExpect(jsonPath("$[0].firstName", is("Frank")))
                .andExpect(jsonPath("$[0].lastName", is("Miller")))
                .andExpect(jsonPath("$[0].email", is("frank.miller@example.com")))
                .andExpect(jsonPath("$[0].grade", is("12C")));
    }

    @Test
    @DisplayName("GET /api/v1/students with blank grade param returns all students with status 200")
    void list_blankGradeParam_returnsAllStudents() throws Exception {
        Student student1 = new Student();
        student1.setFirstName("Grace");
        student1.setLastName("Lee");
        student1.setEmail("grace.lee@example.com");
        student1.setGrade("10A");
        studentRepository.saveAndFlush(student1);

        Student student2 = new Student();
        student2.setFirstName("Henry");
        student2.setLastName("Clark");
        student2.setEmail("henry.clark@example.com");
        student2.setGrade("11B");
        studentRepository.saveAndFlush(student2);

        mockMvc.perform(get("/api/v1/students")
                        .param("grade", "")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)));
    }
}