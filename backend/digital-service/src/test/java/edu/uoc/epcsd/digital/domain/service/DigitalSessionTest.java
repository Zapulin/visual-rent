package edu.uoc.epcsd.digital.domain.service;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DigitalSessionTest {

    private static Validator validator;

    @BeforeAll
    static void setupValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void builder_sets_fields_and_toString_contains_values() {
        DigitalSession s = DigitalSession.builder()
                .id(1L)
                .email("user@example.com")
                .description("desc")
                .status(42L)
                .build();

        assertEquals(1L, s.getId());
        assertEquals("user@example.com", s.getEmail());
        assertEquals("desc", s.getDescription());
        assertEquals(42L, s.getStatus());
        String ts = s.toString();
        assertTrue(ts.contains("1"));
        assertTrue(ts.contains("user@example.com"));
        assertTrue(ts.contains("desc"));
        assertTrue(ts.contains("42"));
    }

    @Test
    void allArgs_constructor_and_setters_work() {
        DigitalSession s = new DigitalSession(5L, "init@example.com", "initial", 7L);

        assertEquals(5L, s.getId());
        assertEquals("init@example.com", s.getEmail());
        assertEquals("initial", s.getDescription());
        assertEquals(7L, s.getStatus());

        s.setEmail("changed@example.com");
        s.setDescription("changed");
        s.setStatus(8L);

        assertEquals("changed@example.com", s.getEmail());
        assertEquals("changed", s.getDescription());
        assertEquals(8L, s.getStatus());
    }

    @Test
    void noArgs_constructor_and_setters_and_equality() {
        DigitalSession fromSetters = new DigitalSession();
        fromSetters.setId(11L);
        fromSetters.setEmail("a@b");
        fromSetters.setDescription("d");
        fromSetters.setStatus(99L);

        DigitalSession fromAllArgs = new DigitalSession(11L, "a@b", "d", 99L);

        assertEquals(fromAllArgs, fromSetters);
        assertEquals(fromAllArgs.hashCode(), fromSetters.hashCode());
    }

    @Test
    void equals_and_hashCode_inequality_checks() {
        DigitalSession a = DigitalSession.builder().id(10L).email("same@example.com").description("same").status(1L).build();
        DigitalSession b = DigitalSession.builder().id(10L).email("same@example.com").description("same").status(1L).build();
        DigitalSession c = DigitalSession.builder().id(11L).email("diff@example.com").description("different").status(2L).build();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        assertNotEquals(a, c);
        assertNotEquals(a.hashCode(), c.hashCode());

        assertNotNull(a);
        String s = a.toString();
        assertTrue(s.contains("10"));
        assertTrue(s.contains("same@example.com"));
    }

    @Test
    void validation_all_null_fields_reports_all_constraints() {
        DigitalSession empty = new DigitalSession(); // all fields null
        Set<ConstraintViolation<DigitalSession>> violations = validator.validate(empty);

        // Expect one violation per @NotNull field (4 fields)
        assertEquals(4, violations.size());
        assertTrue(violations.stream().anyMatch(cv -> "id".equals(cv.getPropertyPath().toString())));
        assertTrue(violations.stream().anyMatch(cv -> "email".equals(cv.getPropertyPath().toString())));
        assertTrue(violations.stream().anyMatch(cv -> "description".equals(cv.getPropertyPath().toString())));
        assertTrue(violations.stream().anyMatch(cv -> "status".equals(cv.getPropertyPath().toString())));
    }

    @Test
    void validation_single_null_email_reports_only_email() {
        DigitalSession s = DigitalSession.builder()
                .id(1L)
                .email(null) // invalid
                .description("d")
                .status(2L)
                .build();

        Set<ConstraintViolation<DigitalSession>> violations = validator.validate(s);
        assertEquals(1, violations.size());
        assertTrue(violations.stream().anyMatch(cv -> "email".equals(cv.getPropertyPath().toString())));
    }
}
