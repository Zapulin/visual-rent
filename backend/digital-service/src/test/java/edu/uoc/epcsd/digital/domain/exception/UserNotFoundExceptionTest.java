package edu.uoc.epcsd.digital.domain.exception;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class UserNotFoundExceptionTest {

    @Test
    void constructor_builds_expected_message_and_is_runtime_exception() {
        UserNotFoundException ex = new UserNotFoundException("user@example.com");

        assertEquals("User with id 'user@example.com' not found", ex.getMessage());
        assertNull(ex.getCause());
        assertInstanceOf(RuntimeException.class, ex);
        assertEquals(DomainException.class, UserNotFoundException.class.getSuperclass());
    }

    @Test
    void constructor_accepts_null_and_renders_null_literal_in_message() {
        UserNotFoundException ex = new UserNotFoundException(null);
        assertEquals("User with id 'null' not found", ex.getMessage());
    }

    @Test
    void thrown_and_can_be_caught_as_runtime_exception() {
        assertThrows(UserNotFoundException.class, () -> { throw new UserNotFoundException("x"); });

        try {
            throw new UserNotFoundException("caught@example.com");
        } catch (RuntimeException e) {
            assertEquals("User with id 'caught@example.com' not found", e.getMessage());
        }
    }

    @Test
    void serialVersionUID_field_exists_and_has_expected_value() throws Exception {
        Field f = UserNotFoundException.class.getDeclaredField("serialVersionUID");
        f.setAccessible(true);
        assertEquals(long.class, f.getType());
        long value = f.getLong(null); // static field
        assertEquals(1L, value);
    }
}
