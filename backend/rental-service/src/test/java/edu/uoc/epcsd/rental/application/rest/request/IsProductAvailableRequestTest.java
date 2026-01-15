package edu.uoc.epcsd.rental.application.rest.request;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.validation.*;
import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class IsProductAvailableRequestTest {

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
        IsProductAvailableRequest req = new IsProductAvailableRequest(100L, "2026-01-01", "2026-01-02");
        assertEquals(100L, req.getProductId());
        assertEquals("2026-01-01", req.getStartDate());
        assertEquals("2026-01-02", req.getEndDate());

        String ts = req.toString();
        assertTrue(ts.contains("productId=100"));
        assertTrue(ts.contains("startDate=2026-01-01"));
        assertTrue(ts.contains("endDate=2026-01-02"));
    }

    @Test
    void noArgsConstructor_and_getters_viaReflection() throws Exception {
        IsProductAvailableRequest req = new IsProductAvailableRequest();

        setField(req, "productId", 55L);
        setField(req, "startDate", "s-date");
        setField(req, "endDate", "e-date");

        assertEquals(55L, req.getProductId());
        assertEquals("s-date", req.getStartDate());
        assertEquals("e-date", req.getEndDate());
    }

    @Test
    void validation_validRequest_noViolations() {
        IsProductAvailableRequest req = new IsProductAvailableRequest(1L, "2026-01-01", "2026-01-02");
        Set<ConstraintViolation<IsProductAvailableRequest>> violations = validator.validate(req);
        assertTrue(violations.isEmpty());
    }

    @Test
    void validation_nullProductId_violation() {
        IsProductAvailableRequest req = new IsProductAvailableRequest(null, "2026-01-01", "2026-01-02");
        Set<ConstraintViolation<IsProductAvailableRequest>> violations = validator.validate(req);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("productId") &&
                        v.getMessage().contains("producte")));
    }

    @Test
    void validation_negativeProductId_violation() {
        IsProductAvailableRequest req = new IsProductAvailableRequest(-5L, "2026-01-01", "2026-01-02");
        Set<ConstraintViolation<IsProductAvailableRequest>> violations = validator.validate(req);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("productId") &&
                        v.getMessage().contains("positiu")));
    }

    @Test
    void validation_blankStartDate_violation() {
        IsProductAvailableRequest req = new IsProductAvailableRequest(1L, "   ", "2026-01-02");
        Set<ConstraintViolation<IsProductAvailableRequest>> violations = validator.validate(req);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("startDate") &&
                        v.getMessage().contains("inici")));
    }

    @Test
    void validation_blankEndDate_violation() {
        IsProductAvailableRequest req = new IsProductAvailableRequest(1L, "2026-01-01", "");
        Set<ConstraintViolation<IsProductAvailableRequest>> violations = validator.validate(req);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("endDate") &&
                        v.getMessage().contains("finalització")));
    }

    // helper to set private fields
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
