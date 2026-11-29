package com.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StudentApiTests {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentService studentService;

    @BeforeEach
    void resetStudents() {
        studentService.clear();
    }

    @Test
    void supportsStudentCrudAndFiltering() throws Exception {
        String request = """
                {"name":"John Doe","email":"john.doe@example.com","major":"Computer Science"}
                """;
        String created = mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name", is("John Doe")))
                .andReturn().getResponse().getContentAsString();
        long id = Long.parseLong(created.replaceAll(".*\\\"id\\\":(\\d+).*", "$1"));

        mockMvc.perform(get("/api/students").param("name", "john"))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/api/students/{id}", id))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email", is("john.doe@example.com")));

        mockMvc.perform(put("/api/students/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"John Updated\",\"email\":\"updated@example.com\",\"major\":\"Math\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name", is("John Updated")));

        mockMvc.perform(delete("/api/students/{id}", id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/students/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsRequiredFieldsAndInvalidEmail() throws Exception {
        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"bad\",\"major\":\"Math\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").exists());
        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Jane\",\"email\":\"bad\",\"major\":\"Math\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").exists());
    }

    @Test
    void missingIdsReturnNotFound() throws Exception {
        mockMvc.perform(get("/api/students/9999")).andExpect(status().isNotFound());
        mockMvc.perform(put("/api/students/9999").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Jane\",\"email\":\"jane@example.com\",\"major\":\"Math\"}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/students/9999")).andExpect(status().isNotFound());
    }

    @Test
    void infoHasAssignmentValues() throws Exception {
        mockMvc.perform(get("/api/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId", is(72958)))
                .andExpect(jsonPath("$.applicationName", is("First Java CRUD REST")))
                .andExpect(jsonPath("$.version", is("1.0.0")));
    }

    @Test
    void statisticsReflectSharedStudentData() throws Exception {
        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Jane Doe\",\"email\":\"jane@example.com\",\"major\":\"Math\"}"))
                .andExpect(status().isCreated());
        mockMvc.perform(get("/api/customers/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCustomers", is(1)))
                .andExpect(jsonPath("$.contributorStudentId", is("73498")));
    }
}
