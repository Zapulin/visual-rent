package edu.uoc.epcsd.digital.application.rest.request;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class CreateDigitalSessionRequestTest {

    private static Validator validator;

    @BeforeAll
    static void setupValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void validRequest_hasNoViolations_and_gettersWork() {
        CreateDigitalSessionRequest req = new CreateDigitalSessionRequest(
                "user@example.com",
                "A meaningful description"
        );

        Set<ConstraintViolation<CreateDigitalSessionRequest>> violations = validator.validate(req);
        assertTrue(violations.isEmpty(), "Expected no validation violations for a valid request");

        assertEquals("user@example.com", req.getEmail());
        assertEquals("A meaningful description", req.getDescription());
    }

    @ParameterizedTest
    @MethodSource("invalidProvider")
    void blankOrNull_violatesNotBlank(String email, String description, String expectedProperty) {
        CreateDigitalSessionRequest req = new CreateDigitalSessionRequest(email, description);

        Set<ConstraintViolation<CreateDigitalSessionRequest>> v = validator.validate(req);
        assertFalse(v.isEmpty());
        assertTrue(v.stream().anyMatch(cv -> expectedProperty.equals(cv.getPropertyPath().toString())));
    }

    private static Stream<Arguments> invalidProvider() {
        return Stream.of(
                Arguments.of(null, "desc", "email"),
                Arguments.of("   ", "desc", "email"),
                Arguments.of("user@example.com", null, "description"),
                Arguments.of("user@example.com", "   ", "description")
        );
    }

    @Test
    void bothFieldsNull_reportBothProperties() {
        CreateDigitalSessionRequest req = new CreateDigitalSessionRequest(
                null,
                null
        );

        Set<ConstraintViolation<CreateDigitalSessionRequest>> v = validator.validate(req);
        assertFalse(v.isEmpty());
        assertTrue(v.stream().anyMatch(cv -> "email".equals(cv.getPropertyPath().toString())));
        assertTrue(v.stream().anyMatch(cv -> "description".equals(cv.getPropertyPath().toString())));
    }
}
