package org.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {
    @Test
    void greetingReturnsWelcomeMessage() {

        // Arrange
        String expectedMessage = "Welcome to the meeting room reservation!";

        // Act
        String actualMessage = Main.greeting();

        // Assert
        assertEquals(expectedMessage, actualMessage);
    }
}