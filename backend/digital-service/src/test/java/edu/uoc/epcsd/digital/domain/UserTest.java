package edu.uoc.epcsd.digital.domain;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    private static Validator validator;

    @BeforeAll
    static void setupValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void builder_sets_fields_and_toString_contains_values() {
        User u = User.builder()
                .id(1L)
                .fullName("John Doe")
                .email("john@example.com")
                .password("secret")
                .phoneNumber("12345")
                .build();

        assertEquals(1L, u.getId());
        assertEquals("John Doe", u.getFullName());
        assertEquals("john@example.com", u.getEmail());
        assertEquals("secret", u.getPassword());
        assertEquals("12345", u.getPhoneNumber());

        String s = u.toString();
        assertTrue(s.contains("John"));
        assertTrue(s.contains("john@example.com"));
        assertTrue(s.contains("12345"));
    }

    @Test
    void allArgs_constructor_and_setters_work() {
        User u = new User(
                2L,
                "Alice",
                "alice@example.com",
                "pw",
                "54321"
        );

        assertEquals(2L, u.getId());
        assertEquals("Alice", u.getFullName());
        assertEquals("alice@example.com", u.getEmail());
        assertEquals("pw", u.getPassword());
        assertEquals("54321", u.getPhoneNumber());

        u.setFullName("Alice Changed");
        u.setEmail("alice2@example.com");
        u.setPassword("newpw");
        u.setPhoneNumber("99999");

        assertEquals("Alice Changed", u.getFullName());
        assertEquals("alice2@example.com", u.getEmail());
        assertEquals("newpw", u.getPassword());
        assertEquals("99999", u.getPhoneNumber());
    }

    @Test
    void equals_hashCode_and_inequality_checks() {
        User a = User.builder()
                .id(10L)
                .fullName("Same")
                .email("same@example.com")
                .password("p")
                .phoneNumber("1")
                .build();

        User b = User.builder()
                .id(10L)
                .fullName("Same")
                .email("same@example.com")
                .password("p")
                .phoneNumber("1")
                .build();

        User c = User.builder()
                .id(11L)
                .fullName("Other")
                .email("other@example.com")
                .password("p2")
                .phoneNumber("2")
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
        User u = new User(); // all fields null

        Set<ConstraintViolation<User>> violations = validator.validate(u);
        // Expect one violation per @NotNull field (5 fields)
        assertEquals(5, violations.size());

        assertTrue(violations.stream().anyMatch(cv -> "id".equals(cv.getPropertyPath().toString())));
        assertTrue(violations.stream().anyMatch(cv -> "fullName".equals(cv.getPropertyPath().toString())));
        assertTrue(violations.stream().anyMatch(cv -> "email".equals(cv.getPropertyPath().toString())));
        assertTrue(violations.stream().anyMatch(cv -> "password".equals(cv.getPropertyPath().toString())));
        assertTrue(violations.stream().anyMatch(cv -> "phoneNumber".equals(cv.getPropertyPath().toString())));
    }

    @Test
    void validation_single_null_field_reports_only_that_constraint() {
        User u = User.builder()
                .id(3L)
                .fullName("Bob")
                .email(null) // invalid
                .password("pw")
                .phoneNumber("000")
                .build();

        Set<ConstraintViolation<User>> violations = validator.validate(u);
        assertEquals(1, violations.size());
        assertTrue(violations.stream().anyMatch(cv -> "email".equals(cv.getPropertyPath().toString())));
    }
}
