package edu.uoc.epcsd.digital.domain.exception;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class DomainExceptionTest {

    @Test
    void constructor_sets_message_and_is_runtime_exception() {
        String msg = "domain error";
        DomainException ex = new DomainException(msg);

        assertEquals(msg, ex.getMessage());
        assertNull(ex.getCause());
        assertInstanceOf(RuntimeException.class, ex);
        // superclass check
        assertEquals(RuntimeException.class, DomainException.class.getSuperclass());
    }

    @Test
    void throws_and_can_be_caught_as_runtime_exception() {
        assertThrows(DomainException.class, () -> { throw new DomainException("thrown"); });

        try {
            throw new DomainException("caught");
        } catch (RuntimeException e) {
            assertEquals("caught", e.getMessage());
        }
    }

    @Test
    void serialVersionUID_field_exists_and_has_expected_value() throws Exception {
        Field f = DomainException.class.getDeclaredField("serialVersionUID");
        f.setAccessible(true);
        assertEquals(long.class, f.getType());
        long value = f.getLong(null); // static field
        assertEquals(1L, value);
    }
}
