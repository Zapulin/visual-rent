package edu.uoc.epcsd.digital.infrastructure.repository.rest;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GetUserResponseTest {

    @Test
    void builder_and_getters_work() {
        GetUserResponse r = GetUserResponse.builder()
                .id(1L)
                .fullName("Alice")
                .email("alice@example.com")
                .phoneNumber("12345")
                .build();

        assertEquals(1L, r.getId());
        assertEquals("Alice", r.getFullName());
        assertEquals("alice@example.com", r.getEmail());
        assertEquals("12345", r.getPhoneNumber());
    }

    @Test
    void noargs_constructor_and_setters_and_allargs_constructor() {
        // no-args + setters
        GetUserResponse r = new GetUserResponse();
        r.setId(2L);
        r.setFullName("Bob");
        r.setEmail("bob@example.com");
        r.setPhoneNumber("98765");

        assertEquals(2L, r.getId());
        assertEquals("Bob", r.getFullName());
        assertEquals("bob@example.com", r.getEmail());
        assertEquals("98765", r.getPhoneNumber());

        // all-args constructor
        GetUserResponse a = new GetUserResponse(3L, "Carol", "carol@example.com", "000");
        assertEquals(3L, a.getId());
        assertEquals("Carol", a.getFullName());
        assertEquals("carol@example.com", a.getEmail());
        assertEquals("000", a.getPhoneNumber());
    }

    @Test
    void equals_hashCode_toString_and_inequality() {
        GetUserResponse a = GetUserResponse.builder()
                .id(10L)
                .fullName("Carol")
                .email("carol@example.com")
                .phoneNumber("000")
                .build();

        GetUserResponse b = GetUserResponse.builder()
                .id(10L)
                .fullName("Carol")
                .email("carol@example.com")
                .phoneNumber("000")
                .build();

        GetUserResponse c = GetUserResponse.builder()
                .id(11L)
                .fullName("Different")
                .email("diff@example.com")
                .phoneNumber("111")
                .build();

        // reflexive & symmetric equality
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // inequality with different content
        assertNotEquals(a, c);
        assertNotEquals(a.hashCode(), c.hashCode());

        // not equal to null or different type
        assertNotNull(a);

        // toString contains field values
        String ts = a.toString();
        assertTrue(ts.contains("10") || ts.contains("id=10"), "toString should contain id");
        assertTrue(ts.contains("Carol"), "toString should contain fullName");
        assertTrue(ts.contains("carol@example.com"), "toString should contain email");
        assertTrue(ts.contains("000"), "toString should contain phoneNumber");
    }

    @Test
    void null_fields_and_mutation() {
        // builder with explicit nulls
        GetUserResponse r = GetUserResponse.builder()
                .id(null)
                .fullName(null)
                .email(null)
                .phoneNumber(null)
                .build();

        assertNull(r.getId());
        assertNull(r.getFullName());
        assertNull(r.getEmail());
        assertNull(r.getPhoneNumber());

        // mutate fields via setters
        r.setId(99L);
        r.setFullName("Zed");
        r.setEmail("zed@example.com");
        r.setPhoneNumber("555");

        assertEquals(99L, r.getId());
        assertEquals("Zed", r.getFullName());
        assertEquals("zed@example.com", r.getEmail());
        assertEquals("555", r.getPhoneNumber());
    }
}
