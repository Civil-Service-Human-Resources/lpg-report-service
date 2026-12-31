package uk.gov.cshr.report.config.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RandomStringGeneratorTest {
    @Test
    void generatesAlphanumericStringsOfRequestedLength() {
        RandomStringGenerator generator = new RandomStringGenerator();
        assertEquals("", generator.generateRandomString(0));
        String result = generator.generateRandomString(128);
        assertEquals(128, result.length());
        assertTrue(result.matches("[a-zA-Z0-9]+"));
        assertThrows(IllegalArgumentException.class, () -> generator.generateRandomString(-1));
    }
}