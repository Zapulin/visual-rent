package edu.uoc.epcsd.digital.domain.exception;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class ProductNotFoundExceptionTest {

    @Test
    void constructor_builds_expected_message_and_is_runtime_exception() {
        ProductNotFoundException ex = new ProductNotFoundException(123L);

        assertEquals("Product with id '123' not found", ex.getMessage());
        assertNull(ex.getCause());
        assertInstanceOf(RuntimeException.class, ex);
        // superclass check
        assertEquals(DomainException.class, ProductNotFoundException.class.getSuperclass());
    }

    @Test
    void constructor_accepts_null_and_renders_null_literal_in_message() {
        ProductNotFoundException ex = new ProductNotFoundException(null);
        assertEquals("Product with id 'null' not found", ex.getMessage());
    }

    @Test
    void thrown_and_can_be_caught_as_runtime_exception() {
        assertThrows(ProductNotFoundException.class, () -> { throw new ProductNotFoundException(55L); });

        try {
            throw new ProductNotFoundException(77L);
        } catch (RuntimeException e) {
            assertEquals("Product with id '77' not found", e.getMessage());
        }
    }

    @Test
    void serialVersionUID_field_exists_and_has_expected_value() throws Exception {
        Field f = ProductNotFoundException.class.getDeclaredField("serialVersionUID");
        f.setAccessible(true);
        assertEquals(long.class, f.getType());
        long value = f.getLong(null); // static field
        assertEquals(1L, value);
    }
}
