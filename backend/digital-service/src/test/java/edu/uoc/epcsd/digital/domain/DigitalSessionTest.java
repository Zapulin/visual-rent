package edu.uoc.epcsd.digital.domain;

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
    void builder_uses_default_status_and_getters_toString() {
        DigitalSession session = DigitalSession.builder()
                .id(1L)
                .email("user@example.com")
                .description("desc")
                .build();

        assertEquals(1L, session.getId());
        assertEquals("user@example.com", session.getEmail());
        assertEquals("desc", session.getDescription());
        assertNotNull(session.getStatus());
        assertEquals(DigitalStatus.AVAILABLE, session.getStatus());

        String ts = session.toString();
        assertTrue(ts.contains("1"));
        assertTrue(ts.contains("user@example.com"));
        assertTrue(ts.contains("desc"));
    }

    @Test
    void allArgs_constructor_and_setters_work() {
        DigitalSession s = new DigitalSession(
                5L,
                "init@example.com",
                "initial",
                DigitalStatus.AVAILABLE
        );

        assertEquals(5L, s.getId());
        assertEquals("init@example.com", s.getEmail());
        assertEquals("initial", s.getDescription());
        assertEquals(DigitalStatus.AVAILABLE, s.getStatus());

        s.setEmail("changed@example.com");
        s.setDescription("changed");
        s.setStatus(DigitalStatus.AVAILABLE);
        assertEquals("changed@example.com", s.getEmail());
        assertEquals("changed", s.getDescription());
    }

    @Test
    void equals_hashCode_and_inequality_checks() {
        DigitalSession a = DigitalSession.builder()
                .id(10L)
                .email("same@example.com")
                .description("same")
                .build();

        DigitalSession b = DigitalSession.builder()
                .id(10L)
                .email("same@example.com")
                .description("same")
                .build();

        DigitalSession c = DigitalSession.builder()
                .id(11L)
                .email("diff@example.com")
                .description("different")
                .build();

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
        DigitalSession s = new DigitalSession(); // all fields null

        Set<ConstraintViolation<DigitalSession>> violations = validator.validate(s);
        // Expect one violation per @NotNull field (3 fields)
        assertEquals(3, violations.size());

        assertTrue(violations.stream().anyMatch(cv -> "id".equals(cv.getPropertyPath().toString())));
        assertTrue(violations.stream().anyMatch(cv -> "email".equals(cv.getPropertyPath().toString())));
        assertTrue(violations.stream().anyMatch(cv -> "description".equals(cv.getPropertyPath().toString())));
    }

    @Test
    void validation_single_null_email_reports_only_email() {
        DigitalSession s = DigitalSession.builder()
                .id(1L)
                .email(null) // invalid
                .description("d")
                .build();

        Set<ConstraintViolation<DigitalSession>> violations = validator.validate(s);
        assertEquals(1, violations.size());
        assertTrue(violations.stream().anyMatch(cv -> "email".equals(cv.getPropertyPath().toString())));
    }
}
