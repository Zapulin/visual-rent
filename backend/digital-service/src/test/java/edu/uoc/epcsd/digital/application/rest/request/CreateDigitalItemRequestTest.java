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

class CreateDigitalItemRequestTest {

    private static Validator validator;

    @BeforeAll
    static void setupValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void validRequest_hasNoViolations_and_gettersWork() {
        CreateDigitalItemRequest req = new CreateDigitalItemRequest(
                1L,
                "A valid description",
                123L,
                456L,
                "http://example.com"
        );

        Set<ConstraintViolation<CreateDigitalItemRequest>> violations = validator.validate(req);
        assertTrue(violations.isEmpty(), "Expected no validation violations for a valid request");

        // getters from Lombok
        assertEquals(1L, req.getDigitalSessionId());
        assertEquals("A valid description", req.getDescription());
        assertEquals(123L, req.getLat());
        assertEquals(456L, req.getLon());
        assertEquals("http://example.com", req.getLink());
    }

    @Test
    void nullDigitalSessionId_violatesNotNull() {
        CreateDigitalItemRequest req = new CreateDigitalItemRequest(
                null,
                "desc",
                1L,
                2L,
                "link"
        );

        Set<ConstraintViolation<CreateDigitalItemRequest>> v = validator.validate(req);
        assertFalse(v.isEmpty());
        assertTrue(v.stream().anyMatch(cv -> "digitalSessionId".equals(cv.getPropertyPath().toString())));
    }

    @ParameterizedTest
    @MethodSource("invalidBlankOrNullProvider")
    void blankOrNull_notBlankFields_violate(String description, String link, String expectedProperty) {
        CreateDigitalItemRequest req = new CreateDigitalItemRequest(
                1L,
                description,
                1L,
                2L,
                link
        );

        Set<ConstraintViolation<CreateDigitalItemRequest>> v = validator.validate(req);
        assertFalse(v.isEmpty());
        assertTrue(v.stream().anyMatch(cv -> expectedProperty.equals(cv.getPropertyPath().toString())));
    }

    private static Stream<Arguments> invalidBlankOrNullProvider() {
        return Stream.of(
                Arguments.of(null, "http://x", "description"),    // null description -> description violation
                Arguments.of("   ", "http://x", "description"),   // blank description -> description violation
                Arguments.of("desc", null, "link"),               // null link -> link violation
                Arguments.of("desc", "   ", "link")               // blank link -> link violation
        );
    }

    @Test
    void nullLat_violatesNotNull() {
        CreateDigitalItemRequest req = new CreateDigitalItemRequest(
                1L,
                "desc",
                null,
                2L,
                "link"
        );

        Set<ConstraintViolation<CreateDigitalItemRequest>> v = validator.validate(req);
        assertFalse(v.isEmpty());
        assertTrue(v.stream().anyMatch(cv -> "lat".equals(cv.getPropertyPath().toString())));
    }

    @Test
    void nullLon_violatesNotNull() {
        CreateDigitalItemRequest req = new CreateDigitalItemRequest(
                1L,
                "desc",
                1L,
                null,
                "link"
        );

        Set<ConstraintViolation<CreateDigitalItemRequest>> v = validator.validate(req);
        assertFalse(v.isEmpty());
        assertTrue(v.stream().anyMatch(cv -> "lon".equals(cv.getPropertyPath().toString())));
    }
}
