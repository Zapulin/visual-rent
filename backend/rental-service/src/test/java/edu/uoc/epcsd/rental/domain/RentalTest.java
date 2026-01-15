package edu.uoc.epcsd.rental.domain;

import org.junit.jupiter.api.Test;

import javax.validation.constraints.NotNull;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class RentalTest {

    @Test
    void noArgsConstructor_and_setters_getters_and_toString() {
        Rental r = new Rental();
        // default constructed fields are null
        assertNull(r.getId());
        assertNull(r.getUserId());
        assertNull(r.getItemId());
        assertNull(r.getStartDate());
        assertNull(r.getEndDate());

        // setters
        r.setId(1L);
        r.setUserId(2L);
        r.setItemId("I1");
        r.setStartDate("2026-01-01");
        r.setEndDate("2026-01-02");

        // getters
        assertEquals(1L, r.getId());
        assertEquals(2L, r.getUserId());
        assertEquals("I1", r.getItemId());
        assertEquals("2026-01-01", r.getStartDate());
        assertEquals("2026-01-02", r.getEndDate());

        // toString includes field values (Lombok-generated)
        String s = r.toString();
        assertTrue(s.contains("id="));
        assertTrue(s.contains("userId="));
        assertTrue(s.contains("itemId="));
    }

    @Test
    void allArgsConstructor_assigns_fields() {
        Rental r = new Rental(10L, 20L, "I20", "2026-02-01", "2026-02-05");
        assertEquals(10L, r.getId());
        assertEquals(20L, r.getUserId());
        assertEquals("I20", r.getItemId());
        assertEquals("2026-02-01", r.getStartDate());
        assertEquals("2026-02-05", r.getEndDate());
    }

    @Test
    void builder_builds_expected_instance() {
        Rental r = Rental.builder()
                .id(100L)
                .userId(200L)
                .itemId("B1")
                .startDate("2026-03-01")
                .endDate("2026-03-02")
                .build();

        assertEquals(100L, r.getId());
        assertEquals(200L, r.getUserId());
        assertEquals("B1", r.getItemId());
        assertEquals("2026-03-01", r.getStartDate());
        assertEquals("2026-03-02", r.getEndDate());
    }

    @Test
    void equals_and_hashCode_and_notEquals() {
        Rental a = Rental.builder().id(1L).userId(1L).itemId("x").startDate("s").endDate("e").build();
        Rental b = Rental.builder().id(1L).userId(1L).itemId("x").startDate("s").endDate("e").build();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // change a field -> not equal
        b.setEndDate("different");
        assertNotEquals(a, b);
    }

    @Test
    void equals_with_null_and_different_type() {
        Rental a = Rental.builder().id(1L).userId(1L).itemId("x").startDate("s").endDate("e").build();
        assertNotEquals(null, a);
        assertNotEquals(new Object(), a);
    }

    @Test
    void fields_have_NotNull_annotation() throws NoSuchFieldException {
        Field fId = Rental.class.getDeclaredField("id");
        Field fUserId = Rental.class.getDeclaredField("userId");
        Field fItemId = Rental.class.getDeclaredField("itemId");
        Field fStart = Rental.class.getDeclaredField("startDate");
        Field fEnd = Rental.class.getDeclaredField("endDate");

        assertNotNull(fId.getAnnotation(NotNull.class));
        assertNotNull(fUserId.getAnnotation(NotNull.class));
        assertNotNull(fItemId.getAnnotation(NotNull.class));
        assertNotNull(fStart.getAnnotation(NotNull.class));
        assertNotNull(fEnd.getAnnotation(NotNull.class));
    }
}
