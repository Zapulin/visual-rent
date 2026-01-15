package edu.uoc.epcsd.rental.application.rest.request;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.validation.*;
import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CreateRentalRequestTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setupValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    @Test
    void allArgsConstructor_getters_andToString() {
        CreateRentalRequest req = new CreateRentalRequest(1L, 2L, "2026-01-01", "2026-01-02");
        assertEquals(1L, req.getUserId());
        assertEquals(2L, req.getProductId());
        assertEquals("2026-01-01", req.getStartDate());
        assertEquals("2026-01-02", req.getEndDate());

        String ts = req.toString();
        assertTrue(ts.contains("userId=1"));
        assertTrue(ts.contains("productId=2"));
        assertTrue(ts.contains("startDate=2026-01-01"));
        assertTrue(ts.contains("endDate=2026-01-02"));
    }

    @Test
    void noArgsConstructor_and_getters_viaReflection() throws Exception {
        CreateRentalRequest req = new CreateRentalRequest();

        // set private fields via reflection to exercise getters when using no-args constructor
        setField(req, "userId", 10L);
        setField(req, "productId", 20L);
        setField(req, "startDate", "s-date");
        setField(req, "endDate", "e-date");

        assertEquals(10L, req.getUserId());
        assertEquals(20L, req.getProductId());
        assertEquals("s-date", req.getStartDate());
        assertEquals("e-date", req.getEndDate());
    }

    @Test
    void validation_validRequest_noViolations() {
        CreateRentalRequest req = new CreateRentalRequest(1L, 2L, "2026-01-01", "2026-01-02");
        Set<ConstraintViolation<CreateRentalRequest>> violations = validator.validate(req);
        assertTrue(violations.isEmpty());
    }

    @Test
    void validation_nullUserId_violation() {
        CreateRentalRequest req = new CreateRentalRequest(null, 2L, "2026-01-01", "2026-01-02");
        Set<ConstraintViolation<CreateRentalRequest>> violations = validator.validate(req);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("userId")
                && v.getMessage().contains("L'usuari")));
    }

    @Test
    void validation_negativeUserId_violation() {
        CreateRentalRequest req = new CreateRentalRequest(-5L, 2L, "2026-01-01", "2026-01-02");
        Set<ConstraintViolation<CreateRentalRequest>> violations = validator.validate(req);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("userId")
                && v.getMessage().contains("positiu")));
    }

    @Test
    void validation_nullProductId_violation() {
        CreateRentalRequest req = new CreateRentalRequest(1L, null, "2026-01-01", "2026-01-02");
        Set<ConstraintViolation<CreateRentalRequest>> violations = validator.validate(req);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("productId")
                && v.getMessage().contains("producte")));
    }

    @Test
    void validation_negativeProductId_violation() {
        CreateRentalRequest req = new CreateRentalRequest(1L, -2L, "2026-01-01", "2026-01-02");
        Set<ConstraintViolation<CreateRentalRequest>> violations = validator.validate(req);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("productId")
                && v.getMessage().contains("positiu")));
    }

    @Test
    void validation_blankStartDate_violation() {
        CreateRentalRequest req = new CreateRentalRequest(1L, 2L, "   ", "2026-01-02");
        Set<ConstraintViolation<CreateRentalRequest>> violations = validator.validate(req);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("startDate")
                && v.getMessage().contains("inici")));
    }

    @Test
    void validation_blankEndDate_violation() {
        CreateRentalRequest req = new CreateRentalRequest(1L, 2L, "2026-01-01", "");
        Set<ConstraintViolation<CreateRentalRequest>> violations = validator.validate(req);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("endDate")
                && v.getMessage().contains("finalització")));
    }

    // helper to set private fields
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
