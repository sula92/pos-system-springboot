package com.idet.pos.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.idet.pos.config.AppProfileMessageProvider;
import com.idet.pos.config.DemoEnvironmentBean;
import com.idet.pos.config.PosConfigurationProperties;
import com.idet.pos.dto.CustomerDemoFilteringDTO;
import com.idet.pos.exception.handler.GlobalExceptionHandler;
import lombok.Builder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


class DemoProfileControllerWebTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        Environment environment = mock(Environment.class);
        when(environment.getActiveProfiles()).thenReturn(new String[]{"dev"});

        AppProfileMessageProvider messageProvider = () -> "Running in DEV profile";
        DemoEnvironmentBean commonBean = new DemoEnvironmentBean("This bean is available in all environments");

        PosConfigurationProperties properties = new PosConfigurationProperties();
        properties.setStoreName("IDT POS Demo Store (DEV)");

        DemoProfileController controller = new DemoProfileController(environment, messageProvider, commonBean, properties);

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        objectMapper = new ObjectMapper();
    }

    @Test
    void postCustomerFilterDemo_withMissingBody_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/demo/filtered-customer")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Required request body is missing or malformed"));
    }

    @Test
    void postCustomerFilterDemo_withValidBody_returnsEchoedPayload() throws Exception {
        CustomerDemoFilteringDTO payload = CustomerDemoFilteringDTO.builder()
                .id("C001")
                .firstName("Nimal")
                .lastName("Perera")
                .email("nimal@example.com")
                .phoneNumber("0771234567")
                .address("Colombo")
                .password("masked")
                .build();

        mockMvc.perform(post("/demo/filtered-customer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("C001"))
                .andExpect(jsonPath("$.email").value("nimal@example.com"));
    }
}

