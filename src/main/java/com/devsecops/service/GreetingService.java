package com.devsecops.service;

import org.springframework.stereotype.Service;

/**
 * GreetingService provides business logic for greeting functionality.
 */
@Service
public class GreetingService {

    /**
     * Generates a personalized greeting message.
     * @param name the name to greet
     * @return the greeting message
     */
    public String generateGreeting(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "Hello, World!";
        }
        return "Hello, " + name.trim() + "!";
    }

    /**
     * Validates if a message is appropriate for echo.
     * @param message the message to validate
     * @return true if valid, false otherwise
     */
    public boolean isValidMessage(String message) {
        return message != null && !message.trim().isEmpty();
    }

    /**
     * Formats a message with a timestamp.
     * @param message the original message
     * @param timestamp the timestamp
     * @return formatted message
     */
    public String formatMessageWithTimestamp(String message, long timestamp) {
        return String.format("[%d] %s", timestamp, message);
    }

    /**
     * Calculates word count in a message.
     * @param message the message
     * @return word count
     */
    public int countWords(String message) {
        if (message == null || message.trim().isEmpty()) {
            return 0;
        }
        return message.trim().split("\\s+").length;
    }

    /**
     * Checks if message is too long (max 5000 characters).
     * @param message the message to check
     * @return true if message length is acceptable, false if too long
     */
    public boolean isMessageLengthAcceptable(String message) {
        return message != null && message.length() <= 5000;
    }
}
