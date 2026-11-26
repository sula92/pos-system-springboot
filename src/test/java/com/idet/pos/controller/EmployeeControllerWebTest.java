package com.idet.pos.controller;

import com.idet.pos.exception.handler.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class EmployeeControllerWebTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new EmployeeController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void employeeEndpoints_returnOk() throws Exception {
        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"name\":\"John\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/employee").param("id", "1").param("name", "John"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/employee/public").param("id", "1").param("name", "John"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/employee/admin").param("id", "1").param("name", "John").param("version", "1"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/employee/admin").param("id", "1").param("name", "John").param("version", "2"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/employee/admin").param("id", "1").param("name", "John").header("X-API-VERSION", "3"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/employee/admin")
                        .param("id", "1")
                        .param("name", "John")
                        .accept("application/vnd.company.employee-v4+json"))
                .andExpect(status().isOk());
    }
}

