package edu.uoc.epcsd.user.application.rest.response;

import edu.uoc.epcsd.user.domain.User;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class AuthResponseTest {

    @Test
    void builder_getters_and_toString() {
        AuthResponse r = AuthResponse.builder()
                .id(1L)
                .email("me@example.com")
                .role("ADMIN")
                .build();

        assertEquals(1L, r.getId());
        assertEquals("me@example.com", r.getEmail());
        assertEquals("ADMIN", r.getRole());

        String ts = r.toString();
        assertNotNull(ts);
        assertTrue(ts.contains("me@example.com"));
        assertTrue(ts.contains("ADMIN"));
    }

    @Test
    void fromUser_transforms_user_into_response() {
        // create a lightweight anonymous subclass of User overriding getters
        User user = new User() {
            @Override
            public Long getId() { return 42L; }
            @Override
            public String getEmail() { return "user@domain.local"; }
            @Override
            public String getRole() { return "USER"; }
        };

        AuthResponse r = AuthResponse.fromUser(user);

        assertEquals(42L, r.getId());
        assertEquals("user@domain.local", r.getEmail());
        assertEquals("USER", r.getRole());
    }

    @Test
    void equals_and_hashCode_and_negative_cases() {
        AuthResponse a = AuthResponse.builder().id(2L).email("a@b").role("R").build();
        AuthResponse b = AuthResponse.builder().id(2L).email("a@b").role("R").build();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        AuthResponse diff = AuthResponse.builder().id(3L).email("a@b").role("R").build();
        assertNotEquals(a, diff);

        assertNotNull(a);
    }

    @Test
    void class_is_public() {
        assertTrue(Modifier.isPublic(AuthResponse.class.getModifiers()));
    }
}
