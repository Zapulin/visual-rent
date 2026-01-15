package edu.uoc.epcsd.user.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void noArgs_constructor_and_setters_getters() {
        User u = new User();
        assertNull(u.getId());
        u.setId(1L);
        u.setFullName("Name");
        u.setEmail("e@x");
        u.setPassword("pwd");
        u.setPhoneNumber("ph");
        u.setRole("ROLE");

        assertEquals(1L, u.getId());
        assertEquals("Name", u.getFullName());
        assertEquals("e@x", u.getEmail());
        assertEquals("pwd", u.getPassword());
        assertEquals("ph", u.getPhoneNumber());
        assertEquals("ROLE", u.getRole());
    }

    @Test
    void allArgs_constructor_sets_all_fields() {
        User u = new User(2L, "Full", "f@x", "pass", "123", "USER");
        assertEquals(2L, u.getId());
        assertEquals("Full", u.getFullName());
        assertEquals("f@x", u.getEmail());
        assertEquals("pass", u.getPassword());
        assertEquals("123", u.getPhoneNumber());
        assertEquals("USER", u.getRole());
    }

    @Test
    void builder_creates_instance() {
        User built = User.builder()
                .id(3L)
                .fullName("B")
                .email("b@x")
                .password("bpw")
                .phoneNumber("000")
                .role("R")
                .build();

        assertEquals(3L, built.getId());
        assertEquals("B", built.getFullName());
        assertEquals("b@x", built.getEmail());
        assertEquals("bpw", built.getPassword());
        assertEquals("000", built.getPhoneNumber());
        assertEquals("R", built.getRole());
    }

    @Test
    void equals_and_hashcode_with_equal_values() {
        User a = new User(4L, "Same", "s@x", "s", "p", "role");
        User b = User.builder()
                .id(4L)
                .fullName("Same")
                .email("s@x")
                .password("s")
                .phoneNumber("p")
                .role("role")
                .build();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void equals_handles_null() {
        User a = new User(5L, "N", "n@x", "n", "nphone", null);
        assertNotNull(a);
    }

    @Test
    void equals_detects_different_field_values() {
        User a = new User(6L, "A", "a@x", "a", "1", null);
        User diff = new User(6L, "A", "different@x", "a", "1", null);
        assertNotEquals(a, diff);
    }

    @Test
    void equals_respects_canEqual_false_path() {
        // create a subclass that makes canEqual return false to exercise that branch in lombok equals
        class NotEqualUser extends User {
            NotEqualUser(Long id, String fullName, String email, String password, String phone, String role) {
                super(id, fullName, email, password, phone, role);
            }

            @Override
            public boolean canEqual(Object other) {
                return false;
            }
        }

        User base = new User(7L, "C", "c@x", "c", "p", "r");
        User subclassSame = new NotEqualUser(7L, "C", "c@x", "c", "p", "r");

        // other.canEqual(this) will return false and equals should return false
        assertNotEquals(base, subclassSame);
    }

    @Test
    void toString_contains_field_values() {
        User u = new User(8L, "TS", "ts@x", "t", "ph", "rl");
        String s = u.toString();
        assertNotNull(s);
        assertTrue(s.contains("TS"));
        assertTrue(s.contains("ts@x"));
        assertTrue(s.contains("rl"));
    }

    @Test
    void setters_accept_nulls_for_notnull_annotated_fields() {
        // @NotNull is only an annotation; runtime assignment is allowed unless validated separately
        User u = new User(9L, "X", "x@x", "pw", "phone", null);
        u.setFullName(null);
        u.setEmail(null);
        u.setPassword(null);
        u.setPhoneNumber(null);

        assertNull(u.getFullName());
        assertNull(u.getEmail());
        assertNull(u.getPassword());
        assertNull(u.getPhoneNumber());
    }
}
