package com.devsecops.controller;

import com.devsecops.controller.HelloController.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for HelloController REST API endpoints.
 * Uses MockMvc to test controller layer without starting the full application context.
 */
@WebMvcTest(HelloController.class)
@DisplayName("HelloController Tests")
class HelloControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ===== Health Endpoint Tests =====

    @Test
    @DisplayName("Health endpoint should return 200 OK with healthy message")
    void testHealthEndpoint_ReturnsOkWithHealthyMessage() throws Exception {
        mockMvc.perform(get("/api/health")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("healthy")));
    }

    @Test
    @DisplayName("Health endpoint should be accessible via GET request")
    void testHealthEndpoint_IsGetEndpoint() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Health endpoint should reject POST requests")
    void testHealthEndpoint_RejectsPostRequest() throws Exception {
        mockMvc.perform(post("/api/health"))
                .andExpect(status().isMethodNotAllowed());
    }

    // ===== Greet Endpoint Tests =====

    @Test
    @DisplayName("Greet endpoint with default parameter should return 'Hello, World!'")
    void testGreetEndpoint_WithoutNameParameter_ReturnsDefaultGreeting() throws Exception {
        mockMvc.perform(get("/api/greet")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", containsString("Hello, World!")));
    }

    @Test
    @DisplayName("Greet endpoint with custom name should return personalized greeting")
    void testGreetEndpoint_WithNameParameter_ReturnsPersonalizedGreeting() throws Exception {
        mockMvc.perform(get("/api/greet")
                .param("name", "DevSecOps")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Hello, DevSecOps!")));
    }

    @Test
    @DisplayName("Greet endpoint should return JSON response with message field")
    void testGreetEndpoint_ReturnsJsonWithMessageField() throws Exception {
        mockMvc.perform(get("/api/greet?name=Test")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("Greet endpoint with special characters in name should handle properly")
    void testGreetEndpoint_WithSpecialCharacters_HandlesGracefully() throws Exception {
        mockMvc.perform(get("/api/greet")
                .param("name", "Test@123")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", containsString("Test@123")));
    }

    @Test
    @DisplayName("Greet endpoint with empty string should use default")
    void testGreetEndpoint_WithEmptyName_UsesDefault() throws Exception {
        mockMvc.perform(get("/api/greet")
                .param("name", "")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", containsString("Hello, !")));
    }

    // ===== Echo Endpoint Tests =====

    @Test
    @DisplayName("Echo endpoint should accept POST request with JSON body")
    void testEchoEndpoint_AcceptsPostWithJsonBody() throws Exception {
        EchoRequest request = new EchoRequest("Test message");
        
        mockMvc.perform(post("/api/echo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Echo endpoint should return the same message in response")
    void testEchoEndpoint_ReturnsSameMessage() throws Exception {
        String testMessage = "Hello Echo";
        EchoRequest request = new EchoRequest(testMessage);
        
        mockMvc.perform(post("/api/echo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is(testMessage)));
    }

    @Test
    @DisplayName("Echo endpoint should include timestamp in response")
    void testEchoEndpoint_IncludesTimestamp() throws Exception {
        EchoRequest request = new EchoRequest("Test");
        
        mockMvc.perform(post("/api/echo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.timestamp").isNumber())
                .andExpect(jsonPath("$.timestamp", greaterThan(0)));
    }

    @Test
    @DisplayName("Echo endpoint should accept multiple requests independently")
    void testEchoEndpoint_HandleMultipleRequests() throws Exception {
        String[] messages = {"First", "Second", "Third"};
        
        for (String message : messages) {
            EchoRequest request = new EchoRequest(message);
            mockMvc.perform(post("/api/echo")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message", is(message)));
        }
    }

    @Test
    @DisplayName("Echo endpoint should reject GET requests")
    void testEchoEndpoint_RejectsGetRequest() throws Exception {
        mockMvc.perform(get("/api/echo"))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    @DisplayName("Echo endpoint should handle long message content")
    void testEchoEndpoint_HandleLongMessage() throws Exception {
        String longMessage = "A".repeat(1000);
        EchoRequest request = new EchoRequest(longMessage);
        
        mockMvc.perform(post("/api/echo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is(longMessage)));
    }

    @Test
    @DisplayName("Echo endpoint should handle null message field gracefully")
    void testEchoEndpoint_WithNullMessage_HandleGracefully() throws Exception {
        String jsonWithNull = "{\"message\": null}";
        
        mockMvc.perform(post("/api/echo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonWithNull))
                .andExpect(status().isOk());
    }

    // ===== Content Type Tests =====

    @Test
    @DisplayName("All endpoints should return JSON content type")
    void testEndpoints_ReturnJsonContentType() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/api/greet"))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    // ===== Error Handling Tests =====

    @Test
    @DisplayName("Non-existent endpoint should return 404")
    void testNonExistentEndpoint_Returns404() throws Exception {
        mockMvc.perform(get("/api/nonexistent"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Malformed JSON in POST request should return 400")
    void testEchoEndpoint_WithMalformedJson_Returns400() throws Exception {
        mockMvc.perform(post("/api/echo")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{invalid json}"))
                .andExpect(status().isBadRequest());
    }
}
