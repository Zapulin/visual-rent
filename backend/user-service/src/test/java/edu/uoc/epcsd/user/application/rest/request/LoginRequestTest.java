package edu.uoc.epcsd.user.application.rest.request;

import org.junit.jupiter.api.Test;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class LoginRequestTest {

    @Test
    void getters_setters_and_toString() {
        LoginRequest req = new LoginRequest();
        req.setEmail("user@example.com");
        req.setPassword("s3cr3t");

        assertEquals("user@example.com", req.getEmail());
        assertEquals("s3cr3t", req.getPassword());

        String ts = req.toString();
        assertNotNull(ts);
        assertTrue(ts.contains("email"));
        assertTrue(ts.contains("user@example.com"));
        assertTrue(ts.contains("password"));
        assertTrue(ts.contains("s3cr3t"));
    }

    @Test
    void equals_hashCode_and_negative_cases() {
        LoginRequest a = new LoginRequest();
        a.setEmail("a@b.com");
        a.setPassword("pwd");

        LoginRequest b = new LoginRequest();
        b.setEmail("a@b.com");
        b.setPassword("pwd");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        LoginRequest diff = new LoginRequest();
        diff.setEmail("other@b.com");
        diff.setPassword("pwd");

        assertNotEquals(a, diff);
        assertNotNull(a);
    }

    @Test
    void fields_have_expected_annotations_and_modifiers() throws NoSuchFieldException {
        Class<LoginRequest> cls = LoginRequest.class;

        // class should be public
        assertTrue(Modifier.isPublic(cls.getModifiers()));

        Field emailField = cls.getDeclaredField("email");
        Field passwordField = cls.getDeclaredField("password");

        // fields count and visibility
        assertEquals(2, cls.getDeclaredFields().length);
        assertTrue(Modifier.isPrivate(emailField.getModifiers()));
        assertTrue(Modifier.isPrivate(passwordField.getModifiers()));

        // annotations present
        assertNotNull(emailField.getAnnotation(NotBlank.class), "email should have @NotBlank");
        assertNotNull(emailField.getAnnotation(Email.class), "email should have @Email");

        assertNotNull(passwordField.getAnnotation(NotBlank.class), "password should have @NotBlank");
    }
}
