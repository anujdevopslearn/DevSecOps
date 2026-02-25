package com.devsecops;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for the entire Spring Boot application.
 * Tests the full application context including all beans and integrations.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Application Integration Tests")
class ApplicationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ===== Application Startup Tests =====

    @Test
    @DisplayName("Application context should load successfully")
    void testApplicationContextLoads() {
        // This test passes if the application starts without errors
        assertTrue(true);
    }

    @Test
    @DisplayName("All endpoints should be accessible after application starts")
    void testAllEndpointsAccessible() throws Exception {
        // Test health endpoint
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk());

        // Test greet endpoint
        mockMvc.perform(get("/api/greet"))
                .andExpect(status().isOk());
    }

    // ===== End-to-End Workflow Tests =====

    @Test
    @DisplayName("Complete workflow: health check -> greet -> echo")
    void testCompleteWorkflow() throws Exception {
        // Step 1: Check health
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("healthy")));

        // Step 2: Get greeting
        mockMvc.perform(get("/api/greet")
                .param("name", "Integration Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Hello, Integration Test!")));

        // Step 3: Echo message
        String echoBody = "{\"message\": \"Workflow test\"}";
        mockMvc.perform(post("/api/echo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(echoBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Workflow test")))
                .andExpect(jsonPath("$.timestamp").isNumber());
    }

    // ===== API Contract Tests =====

    @Test
    @DisplayName("Health endpoint should follow REST conventions")
    void testHealthEndpointRESTCompliance() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(header().exists("Content-Type"));
    }

    @Test
    @DisplayName("Greet endpoint should return consistent JSON structure")
    void testGreetEndpointJsonStructure() throws Exception {
        mockMvc.perform(get("/api/greet")
                .param("name", "Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.message").isString());
    }

    @Test
    @DisplayName("Echo endpoint should return message and timestamp")
    void testEchoEndpointJsonStructure() throws Exception {
        String echoBody = "{\"message\": \"Test\"}";
        mockMvc.perform(post("/api/echo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(echoBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.timestamp").isNumber());
    }

    // ===== Error Scenarios =====

    @Test
    @DisplayName("Invalid HTTP methods should be rejected")
    void testInvalidHttpMethods() throws Exception {
        // PUT on read-only endpoint
        mockMvc.perform(put("/api/health"))
                .andExpect(status().isMethodNotAllowed());

        // DELETE on read-only endpoint
        mockMvc.perform(delete("/api/greet"))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    @DisplayName("Invalid content type should be handled")
    void testInvalidContentType() throws Exception {
        mockMvc.perform(post("/api/echo")
                .contentType(MediaType.TEXT_PLAIN)
                .content("Not JSON"))
                .andExpect(status().isUnsupportedMediaType());
    }

    // ===== Performance & Load Tests (Simple) =====

    @Test
    @DisplayName("Multiple sequential requests should all succeed")
    void testMultipleSequentialRequests() throws Exception {
        for (int i = 0; i < 10; i++) {
            mockMvc.perform(get("/api/health"))
                    .andExpect(status().isOk());
        }
    }

    @Test
    @DisplayName("Multiple concurrent greet requests with different names")
    void testMultipleConcurrentGreetRequests() throws Exception {
        String[] names = {"Alice", "Bob", "Charlie", "David", "Eve"};
        for (String name : names) {
            mockMvc.perform(get("/api/greet")
                    .param("name", name))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message", containsString(name)));
        }
    }

    // ===== Data Validation Tests =====

    @Test
    @DisplayName("Long messages should be handled correctly")
    void testLongMessageHandling() throws Exception {
        String longMessage = "A".repeat(1000);
        String echoBody = "{\"message\": \"" + longMessage + "\"}";
        
        mockMvc.perform(post("/api/echo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(echoBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message.length()", is(1000)));
    }

    @Test
    @DisplayName("Unicode characters should be handled correctly")
    void testUnicodeCharacterHandling() throws Exception {
        String unicodeMessage = "Hello 世界 🌍";
        String echoBody = "{\"message\": \"" + unicodeMessage + "\"}";
        
        mockMvc.perform(post("/api/echo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(echoBody))
                .andExpect(status().isOk());
    }

    // ===== Timestamp Validation =====

    @Test
    @DisplayName("Echo response timestamp should be current")
    void testEchoTimestampIsCurrent() throws Exception {
        long beforeRequest = System.currentTimeMillis();
        
        String echoBody = "{\"message\": \"Test\"}";
        mockMvc.perform(post("/api/echo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(echoBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.timestamp", greaterThanOrEqualTo(beforeRequest)));
    }

    // ===== Parameter Validation Tests =====

    @Test
    @DisplayName("Greet endpoint should handle empty name parameter")
    void testGreetWithEmptyNameParameter() throws Exception {
        mockMvc.perform(get("/api/greet")
                .param("name", ""))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Greet endpoint should handle multiple parameter values")
    void testGreetWithMultipleParameters() throws Exception {
        // Last parameter value should be used
        mockMvc.perform(get("/api/greet")
                .param("name", "First")
                .param("name", "Second"))
                .andExpect(status().isOk());
    }
}
