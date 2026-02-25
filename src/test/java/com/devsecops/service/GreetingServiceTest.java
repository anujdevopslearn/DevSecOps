package com.devsecops.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for GreetingService business logic.
 */
@SpringBootTest
@DisplayName("GreetingService Tests")
class GreetingServiceTest {

    private GreetingService greetingService;

    @BeforeEach
    void setUp() {
        greetingService = new GreetingService();
    }

    // ===== generateGreeting Tests =====

    @Test
    @DisplayName("generateGreeting should return default greeting for null name")
    void testGenerateGreeting_WithNullName_ReturnsDefault() {
        String result = greetingService.generateGreeting(null);
        assertEquals("Hello, World!", result);
    }

    @Test
    @DisplayName("generateGreeting should return default greeting for empty name")
    void testGenerateGreeting_WithEmptyName_ReturnsDefault() {
        String result = greetingService.generateGreeting("");
        assertEquals("Hello, World!", result);
    }

    @Test
    @DisplayName("generateGreeting should return default greeting for whitespace only")
    void testGenerateGreeting_WithWhitespaceOnly_ReturnsDefault() {
        String result = greetingService.generateGreeting("   ");
        assertEquals("Hello, World!", result);
    }

    @Test
    @DisplayName("generateGreeting should return personalized greeting for valid name")
    void testGenerateGreeting_WithValidName_ReturnsPersonalizedGreeting() {
        String result = greetingService.generateGreeting("Alice");
        assertEquals("Hello, Alice!", result);
    }

    @Test
    @DisplayName("generateGreeting should trim whitespace from name")
    void testGenerateGreeting_TrimsWhitespace() {
        String result = greetingService.generateGreeting("  Bob  ");
        assertEquals("Hello, Bob!", result);
    }

    @Test
    @DisplayName("generateGreeting should handle special characters in name")
    void testGenerateGreeting_WithSpecialCharacters() {
        String result = greetingService.generateGreeting("O'Brien-Smith");
        assertEquals("Hello, O'Brien-Smith!", result);
    }

    // ===== isValidMessage Tests =====

    @Test
    @DisplayName("isValidMessage should return false for null message")
    void testIsValidMessage_WithNull_ReturnsFalse() {
        assertFalse(greetingService.isValidMessage(null));
    }

    @Test
    @DisplayName("isValidMessage should return false for empty message")
    void testIsValidMessage_WithEmptyString_ReturnsFalse() {
        assertFalse(greetingService.isValidMessage(""));
    }

    @Test
    @DisplayName("isValidMessage should return false for whitespace only")
    void testIsValidMessage_WithWhitespaceOnly_ReturnsFalse() {
        assertFalse(greetingService.isValidMessage("   "));
    }

    @Test
    @DisplayName("isValidMessage should return true for valid message")
    void testIsValidMessage_WithValidMessage_ReturnsTrue() {
        assertTrue(greetingService.isValidMessage("Hello"));
    }

    @Test
    @DisplayName("isValidMessage should return true for message with leading/trailing whitespace")
    void testIsValidMessage_WithWhitespace_ReturnsTrue() {
        assertTrue(greetingService.isValidMessage("  Hello  "));
    }

    // ===== formatMessageWithTimestamp Tests =====

    @Test
    @DisplayName("formatMessageWithTimestamp should include timestamp and message")
    void testFormatMessageWithTimestamp_IncludesTimestampAndMessage() {
        String result = greetingService.formatMessageWithTimestamp("test", 1234567890L);
        assertTrue(result.contains("1234567890"));
        assertTrue(result.contains("test"));
    }

    @Test
    @DisplayName("formatMessageWithTimestamp should follow format [timestamp] message")
    void testFormatMessageWithTimestamp_FollowsCorrectFormat() {
        String result = greetingService.formatMessageWithTimestamp("hello", 999L);
        assertEquals("[999] hello", result);
    }

    // ===== countWords Tests =====

    @Test
    @DisplayName("countWords should return 0 for null message")
    void testCountWords_WithNull_ReturnsZero() {
        assertEquals(0, greetingService.countWords(null));
    }

    @Test
    @DisplayName("countWords should return 0 for empty message")
    void testCountWords_WithEmptyString_ReturnsZero() {
        assertEquals(0, greetingService.countWords(""));
    }

    @Test
    @DisplayName("countWords should return 1 for single word")
    void testCountWords_WithSingleWord_ReturnsOne() {
        assertEquals(1, greetingService.countWords("Hello"));
    }

    @Test
    @DisplayName("countWords should count multiple words correctly")
    void testCountWords_WithMultipleWords_CountsCorrectly() {
        assertEquals(4, greetingService.countWords("Hello world this is a test"));
    }

    @Test
    @DisplayName("countWords should handle multiple spaces between words")
    void testCountWords_WithMultipleSpaces_CountsCorrectly() {
        assertEquals(3, greetingService.countWords("Hello    world    test"));
    }

    @Test
    @DisplayName("countWords should ignore leading and trailing whitespace")
    void testCountWords_IgnoresLeadingTrailingWhitespace() {
        assertEquals(2, greetingService.countWords("  Hello world  "));
    }

    // ===== isMessageLengthAcceptable Tests =====

    @Test
    @DisplayName("isMessageLengthAcceptable should return false for null message")
    void testIsMessageLengthAcceptable_WithNull_ReturnsFalse() {
        assertFalse(greetingService.isMessageLengthAcceptable(null));
    }

    @Test
    @DisplayName("isMessageLengthAcceptable should return true for empty message")
    void testIsMessageLengthAcceptable_WithEmptyString_ReturnsTrue() {
        assertTrue(greetingService.isMessageLengthAcceptable(""));
    }

    @Test
    @DisplayName("isMessageLengthAcceptable should return true for message within limit")
    void testIsMessageLengthAcceptable_WithinLimit_ReturnsTrue() {
        assertTrue(greetingService.isMessageLengthAcceptable("Hello world"));
    }

    @Test
    @DisplayName("isMessageLengthAcceptable should return true for message at limit (5000 chars)")
    void testIsMessageLengthAcceptable_AtLimit_ReturnsTrue() {
        String message = "A".repeat(5000);
        assertTrue(greetingService.isMessageLengthAcceptable(message));
    }

    @Test
    @DisplayName("isMessageLengthAcceptable should return false for message exceeding limit")
    void testIsMessageLengthAcceptable_ExceedingLimit_ReturnsFalse() {
        String message = "A".repeat(5001);
        assertFalse(greetingService.isMessageLengthAcceptable(message));
    }

    @Test
    @DisplayName("isMessageLengthAcceptable should return false for very long message")
    void testIsMessageLengthAcceptable_VeryLongMessage_ReturnsFalse() {
        String message = "A".repeat(10000);
        assertFalse(greetingService.isMessageLengthAcceptable(message));
    }
}
