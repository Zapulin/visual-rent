package edu.uoc.epcsd.digital.domain;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DigitalItemTest {

    private static Validator validator;

    @BeforeAll
    static void setupValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void builder_uses_default_status_and_getters_toString() {
        DigitalItem item = DigitalItem.builder()
                .id(1L)
                .digitalsessionid(2L)
                .description("desc")
                .lat(10L)
                .lon(20L)
                .link("http://x")
                .build();

        assertEquals(1L, item.getId());
        assertEquals(2L, item.getDigitalsessionid());
        assertEquals("desc", item.getDescription());
        assertEquals(10L, item.getLat());
        assertEquals(20L, item.getLon());
        assertEquals("http://x", item.getLink());
        assertNotNull(item.getStatus());
        assertEquals(DigitalStatus.AVAILABLE, item.getStatus());

        String ts = item.toString();
        assertTrue(ts.contains("1"));
        assertTrue(ts.contains("desc"));
        assertTrue(ts.contains("http://x"));
    }

    @Test
    void allArgs_constructor_and_setters_work() {
        DigitalItem item = new DigitalItem(
                5L,
                6L,
                "initial",
                7L,
                8L,
                "link",
                DigitalStatus.AVAILABLE
        );

        assertEquals(5L, item.getId());
        assertEquals(6L, item.getDigitalsessionid());
        assertEquals("initial", item.getDescription());
        assertEquals(7L, item.getLat());
        assertEquals(8L, item.getLon());
        assertEquals("link", item.getLink());
        assertEquals(DigitalStatus.AVAILABLE, item.getStatus());

        item.setDescription("changed");
        item.setLink("newlink");
        assertEquals("changed", item.getDescription());
        assertEquals("newlink", item.getLink());
    }

    @Test
    void equals_hashCode_and_inequality_checks() {
        DigitalItem a = DigitalItem.builder()
                .id(10L)
                .digitalsessionid(11L)
                .description("same")
                .lat(1L)
                .lon(2L)
                .link("u")
                .build();

        DigitalItem b = DigitalItem.builder()
                .id(10L)
                .digitalsessionid(11L)
                .description("same")
                .lat(1L)
                .lon(2L)
                .link("u")
                .build();

        DigitalItem c = DigitalItem.builder()
                .id(99L)
                .digitalsessionid(11L)
                .description("different")
                .lat(1L)
                .lon(2L)
                .link("u")
                .build();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        assertNotEquals(a, c);
        assertNotEquals(a.hashCode(), c.hashCode());

        assertNotNull(a);

        String s = a.toString();
        assertTrue(s.contains("10"));
        assertTrue(s.contains("same"));
    }

    @Test
    void validation_all_null_fields_reports_all_constraints() {
        DigitalItem item = new DigitalItem(); // all fields null

        Set<ConstraintViolation<DigitalItem>> violations = validator.validate(item);
        // Expect one violation per @NotNull field (6 fields)
        assertEquals(6, violations.size());

        assertTrue(violations.stream().anyMatch(cv -> "id".equals(cv.getPropertyPath().toString())));
        assertTrue(violations.stream().anyMatch(cv -> "digitalsessionid".equals(cv.getPropertyPath().toString())));
        assertTrue(violations.stream().anyMatch(cv -> "description".equals(cv.getPropertyPath().toString())));
        assertTrue(violations.stream().anyMatch(cv -> "lat".equals(cv.getPropertyPath().toString())));
        assertTrue(violations.stream().anyMatch(cv -> "lon".equals(cv.getPropertyPath().toString())));
        assertTrue(violations.stream().anyMatch(cv -> "link".equals(cv.getPropertyPath().toString())));
    }

    @Test
    void validation_single_null_description_reports_only_description() {
        DigitalItem item = DigitalItem.builder()
                .id(1L)
                .digitalsessionid(2L)
                .description(null) // invalid
                .lat(3L)
                .lon(4L)
                .link("l")
                .build();

        Set<ConstraintViolation<DigitalItem>> violations = validator.validate(item);
        assertEquals(1, violations.size());
        assertTrue(violations.stream().anyMatch(cv -> "description".equals(cv.getPropertyPath().toString())));
    }
}
