package edu.uoc.epcsd.digital.domain.service;

import edu.uoc.epcsd.digital.domain.DigitalStatus;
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
    void builder_sets_fields_and_status_default_and_toString_contains_values() {
        DigitalItem item = DigitalItem.builder()
                .id(1L)
                .digitalSessionId(2L)
                .description("desc")
                .lat(10L)
                .lon(20L)
                .link("http://example")
                .build();

        assertEquals(1L, item.getId());
        assertEquals(2L, item.getDigitalSessionId());
        assertEquals("desc", item.getDescription());
        assertEquals(10L, item.getLat());
        assertEquals(20L, item.getLon());
        assertEquals("http://example", item.getLink());
        // default provided by @Builder.Default
        assertSame(DigitalStatus.AVAILABLE, item.getStatus());

        String s = item.toString();
        assertTrue(s.contains("desc"));
        assertTrue(s.contains("http://example"));
        assertTrue(s.contains(DigitalStatus.AVAILABLE.name()));
    }

    @Test
    void builder_allows_setting_custom_status_and_equals_hashCode_behave() {
        DigitalItem a = DigitalItem.builder()
                .id(5L)
                .digitalSessionId(6L)
                .description("d")
                .lat(1L)
                .lon(2L)
                .link("l")
                .status(DigitalStatus.NOT_AVAILABLE)
                .build();

        DigitalItem b = DigitalItem.builder()
                .id(5L)
                .digitalSessionId(6L)
                .description("d")
                .lat(1L)
                .lon(2L)
                .link("l")
                .status(DigitalStatus.NOT_AVAILABLE)
                .build();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertSame(DigitalStatus.NOT_AVAILABLE, a.getStatus());

        DigitalItem c = DigitalItem.builder()
                .id(7L)
                .digitalSessionId(8L)
                .description("other")
                .lat(3L)
                .lon(4L)
                .link("l2")
                .status(DigitalStatus.REVIEW_PENDING)
                .build();

        assertNotEquals(a, c);
    }

    @Test
    void noArgs_constructor_and_allArgs_constructor_and_setters_getters() {
        // no-args + setters
        DigitalItem fromSetters = new DigitalItem();
        fromSetters.setId(11L);
        fromSetters.setDigitalSessionId(12L);
        fromSetters.setDescription("s");
        fromSetters.setLat(21L);
        fromSetters.setLon(22L);
        fromSetters.setLink("link");
        fromSetters.setStatus(DigitalStatus.REVIEW_PENDING);

        // all-args constructor (matches lombok generated order)
        DigitalItem fromAllArgs = new DigitalItem(
                11L,
                12L,
                "s",
                21L,
                22L,
                "link",
                DigitalStatus.REVIEW_PENDING
        );

        assertEquals(fromAllArgs, fromSetters);
        assertEquals(fromAllArgs.getDescription(), fromSetters.getDescription());
        assertEquals(fromAllArgs.getLink(), fromSetters.getLink());
    }

    @Test
    void validation_all_null_fields_reports_all_constraints() {
        DigitalItem empty = new DigitalItem(); // all fields null
        Set<ConstraintViolation<DigitalItem>> violations = validator.validate(empty);

        // Expect one violation per @NotNull field (7 fields)
        assertEquals(6, violations.size());
        assertTrue(violations.stream().anyMatch(cv -> "id".equals(cv.getPropertyPath().toString())));
        assertTrue(violations.stream().anyMatch(cv -> "digitalSessionId".equals(cv.getPropertyPath().toString())));
        assertTrue(violations.stream().anyMatch(cv -> "description".equals(cv.getPropertyPath().toString())));
        assertTrue(violations.stream().anyMatch(cv -> "lat".equals(cv.getPropertyPath().toString())));
        assertTrue(violations.stream().anyMatch(cv -> "lon".equals(cv.getPropertyPath().toString())));
        assertTrue(violations.stream().anyMatch(cv -> "link".equals(cv.getPropertyPath().toString())));
    }

    @Test
    void validation_single_null_field_reports_only_that_constraint() {
        DigitalItem oneNull = DigitalItem.builder()
                .id(21L)
                .digitalSessionId(22L)
                .description(null) // invalid
                .lat(31L)
                .lon(32L)
                .link("u")
                .build();

        Set<ConstraintViolation<DigitalItem>> violations = validator.validate(oneNull);
        assertEquals(1, violations.size());
        assertTrue(violations.stream().anyMatch(cv -> "description".equals(cv.getPropertyPath().toString())));
    }
}
