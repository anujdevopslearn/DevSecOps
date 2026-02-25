package com.devsecops.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Simple REST Controller with demo endpoints.
 */
@RestController
@RequestMapping("/api")
public class HelloController {

    /**
     * Health check endpoint.
     * @return HTTP 200 with OK message
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Application is running healthy!");
    }

    /**
     * Simple greeting endpoint.
     * @param name optional name parameter (default: World)
     * @return greeting message
     */
    @GetMapping("/greet")
    public ResponseEntity<GreetingResponse> greet(@RequestParam(defaultValue = "World") String name) {
        GreetingResponse response = new GreetingResponse("Hello, " + name + "!");
        return ResponseEntity.ok(response);
    }

    /**
     * Echo endpoint - POST request with JSON body.
     * @param request the request object
     * @return the same request echoed back
     */
    @PostMapping("/echo")
    public ResponseEntity<EchoResponse> echo(@RequestBody EchoRequest request) {
        EchoResponse response = new EchoResponse(request.getMessage(), System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }

    /**
     * Simple greeting response object.
     */
    public static class GreetingResponse {
        public final String message;

        public GreetingResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

    /**
     * Simple echo request object.
     */
    public static class EchoRequest {
        private String message;

        public EchoRequest() {}

        public EchoRequest(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }

    /**
     * Simple echo response object.
     */
    public static class EchoResponse {
        public final String message;
        public final long timestamp;

        public EchoResponse(String message, long timestamp) {
            this.message = message;
            this.timestamp = timestamp;
        }

        public String getMessage() {
            return message;
        }

        public long getTimestamp() {
            return timestamp;
        }
    }
}
