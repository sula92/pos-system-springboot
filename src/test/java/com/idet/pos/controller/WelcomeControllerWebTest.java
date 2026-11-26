package com.idet.pos.controller;

import com.idet.pos.exception.handler.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.MessageSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Locale;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class WelcomeControllerWebTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        MessageSource messageSource = mock(MessageSource.class);
        when(messageSource.getMessage(eq("greeting"), isNull(), eq(Locale.ENGLISH))).thenReturn("Welcome");
        when(messageSource.getMessage(eq("greeting"), isNull(), eq(Locale.FRENCH))).thenReturn("Bienvenue");

        WelcomeController controller = new WelcomeController(messageSource);

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void welcome_withoutAcceptLanguageHeader_defaultsToEnglish() throws Exception {
        mockMvc.perform(get("/welcome"))
                .andExpect(status().isOk())
                .andExpect(content().string("Welcome"));
    }

    @Test
    void welcome_withAcceptLanguageHeader_returnsLocalizedMessage() throws Exception {
        mockMvc.perform(get("/welcome").header("Accept-Language", "fr"))
                .andExpect(status().isOk())
                .andExpect(content().string("Bienvenue"));
    }
}

