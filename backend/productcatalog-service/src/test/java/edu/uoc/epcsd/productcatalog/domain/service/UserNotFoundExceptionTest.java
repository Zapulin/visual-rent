package edu.uoc.epcsd.productcatalog.domain.service;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class UserNotFoundExceptionTest {

    @Test
    void constructor_withEmail_setsExpectedMessage_andIsRuntimeException() {
        String email = "user@example.com";
        UserNotFoundException ex = new UserNotFoundException(email);

        assertTrue(ex instanceof RuntimeException);
        assertNull(ex.getCause());
        assertEquals("User with email 'user@example.com' not found", ex.getMessage());

        String s = ex.toString();
        assertNotNull(s);
        assertTrue(s.contains("UserNotFoundException"));
        assertTrue(s.contains("User with email 'user@example.com' not found"));
    }

    @Test
    void constructor_withNullEmail_usesLiteralNullInMessage() {
        UserNotFoundException ex = new UserNotFoundException(null);
        assertEquals("User with email 'null' not found", ex.getMessage());
    }

    @Test
    void serialVersionUID_field_exists_and_isOne() throws Exception {
        Field f = UserNotFoundException.class.getDeclaredField("serialVersionUID");
        int mods = f.getModifiers();
        assertTrue(Modifier.isStatic(mods));
        assertTrue(Modifier.isFinal(mods));
        f.setAccessible(true);
        Object value = f.get(null);
        assertTrue(value instanceof Long);
        assertEquals(1L, ((Long) value).longValue());
    }
}
