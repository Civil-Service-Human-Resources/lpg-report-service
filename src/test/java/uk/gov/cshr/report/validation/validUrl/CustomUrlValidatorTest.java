package uk.gov.cshr.report.validation.validUrl;

import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class CustomUrlValidatorTest {

    CustomUrlValidator customUrlValidator;

    @Test
    void isValid() {
        customUrlValidator = new CustomUrlValidator(List.of("https", "http"), null, null);
        assertTrue(customUrlValidator.isValid("https://test.com", mock(ConstraintValidatorContext.class)));
    }

    @Test
    void isNotValid() {
        customUrlValidator = new CustomUrlValidator(List.of("https"), null, null);
        assertFalse(customUrlValidator.isValid("http://test.com", mock(ConstraintValidatorContext.class)));
    }

    @Test
    void validatesSyntaxHostAndPort() {
        customUrlValidator = new CustomUrlValidator(List.of("https"), "test.com", 8443);
        assertTrue(customUrlValidator.isValid(null, null));
        assertTrue(customUrlValidator.isValid("", null));
        assertTrue(customUrlValidator.isValid("https://test.com:8443/path?q=1", null));
        assertFalse(customUrlValidator.isValid("https://test.com:8443/bad path", null));
        assertFalse(customUrlValidator.isValid("/relative", null));
        assertFalse(customUrlValidator.isValid("https://other.com:8443", null));
        assertFalse(customUrlValidator.isValid("https://test.com", null));
        assertFalse(customUrlValidator.isValid("unknown://test.com:8443", null));
    }
}
