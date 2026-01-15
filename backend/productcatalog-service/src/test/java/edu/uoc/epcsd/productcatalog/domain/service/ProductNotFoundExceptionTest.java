package edu.uoc.epcsd.productcatalog.domain.service;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class ProductNotFoundExceptionTest {

    @Test
    void constructor_withId_setsExpectedMessage_andIsRuntimeException() {
        Long id = 123L;
        ProductNotFoundException ex = new ProductNotFoundException(id);

        assertTrue(ex instanceof RuntimeException);
        assertNull(ex.getCause());
        assertEquals("Product with id '123' not found", ex.getMessage());
        // toString includes class name and message
        assertTrue(ex.toString().contains("ProductNotFoundException"));
        assertTrue(ex.toString().contains("Product with id '123' not found"));
    }

    @Test
    void constructor_withNullId_usesLiteralNullInMessage() {
        ProductNotFoundException ex = new ProductNotFoundException(null);

        assertEquals("Product with id 'null' not found", ex.getMessage());
    }

    @Test
    void serialVersionUID_field_exists_and_isOne() throws Exception {
        Field f = ProductNotFoundException.class.getDeclaredField("serialVersionUID");
        assertTrue(Modifier.isStatic(f.getModifiers()));
        assertTrue(Modifier.isFinal(f.getModifiers()));
        f.setAccessible(true);
        Object value = f.get(null);
        assertTrue(value instanceof Long);
        assertEquals(1L, ((Long) value).longValue());
    }
}
