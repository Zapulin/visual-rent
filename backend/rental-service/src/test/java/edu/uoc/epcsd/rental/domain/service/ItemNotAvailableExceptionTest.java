package edu.uoc.epcsd.rental.domain.service;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class ItemNotAvailableExceptionTest {

    @Test
    void constructor_builds_expectedMessage_and_isRuntimeException() {
        ItemNotAvailableException ex = new ItemNotAvailableException("item-1", "2026-01-01", "2026-01-02");

        String expected = "Item with id 'item-1' is not available from 2026-01-01 to 2026-01-02";
        assertEquals(expected, ex.getMessage());
        assertTrue(ex instanceof RuntimeException);
    }

    @Test
    void serialVersionUID_field_isPrivateStaticFinalLong_and_valueIsOne() throws Exception {
        Field f = ItemNotAvailableException.class.getDeclaredField("serialVersionUID");

        int mods = f.getModifiers();
        assertTrue(Modifier.isPrivate(mods), "serialVersionUID should be private");
        assertTrue(Modifier.isStatic(mods), "serialVersionUID should be static");
        assertTrue(Modifier.isFinal(mods), "serialVersionUID should be final");
        assertEquals(long.class, f.getType(), "serialVersionUID should be of type long");

        f.setAccessible(true);
        long value = f.getLong(null);
        assertEquals(1L, value);
    }
}
