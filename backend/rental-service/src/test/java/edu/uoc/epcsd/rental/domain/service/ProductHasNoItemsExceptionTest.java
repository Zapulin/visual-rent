package edu.uoc.epcsd.rental.domain.service;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class ProductHasNoItemsExceptionTest {

    @Test
    void constructor_builds_expectedMessage_and_isRuntimeException() {
        ProductHasNoItemsException ex = new ProductHasNoItemsException(42L);

        String expected = "Product with id '42' has no items available";
        assertEquals(expected, ex.getMessage());
        assertTrue(ex instanceof RuntimeException);
    }

    @Test
    void serialVersionUID_field_isPrivateStaticFinalLong_and_valueIsOne() throws Exception {
        Field f = ProductHasNoItemsException.class.getDeclaredField("serialVersionUID");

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
