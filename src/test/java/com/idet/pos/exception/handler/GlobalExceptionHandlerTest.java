package com.idet.pos.exception.handler;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler globalExceptionHandler = new GlobalExceptionHandler();

    @Test
    void handleNoResourceFound_returnsNotFoundStatus() {
        NoResourceFoundException exception = new NoResourceFoundException(HttpMethod.GET, "/swagger-ui.htm", "No static resource");

        ResponseEntity<Map<String, Object>> response = globalExceptionHandler.handleNoResourceFound(exception);

        assertEquals(404, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().get("status"));
    }
}

