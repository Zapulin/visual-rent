package edu.uoc.epcsd.rental.infrastructure.repository.rest;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GetUserResponseTest {

    @Test
    void allArgsConstructor_and_getters_work() {
        GetUserResponse resp = new GetUserResponse(
                10L,
                "Jane Doe",
                "jane@uoc.com",
                "555-1234"
        );

        assertEquals(10L, resp.getId());
        assertEquals("Jane Doe", resp.getFullName());
        assertEquals("jane@uoc.com", resp.getEmail());
        assertEquals("555-1234", resp.getPhoneNumber());
    }

    @Test
    void noArgsConstructor_setters_and_toString() {
        GetUserResponse resp = new GetUserResponse();
        resp.setId(20L);
        resp.setFullName("John Smith");
        resp.setEmail("john@uoc.com");
        resp.setPhoneNumber("555-5678");

        assertEquals(20L, resp.getId());
        assertEquals("John Smith", resp.getFullName());
        assertEquals("john@uoc.com", resp.getEmail());
        assertEquals("555-5678", resp.getPhoneNumber());

        String ts = resp.toString();
        assertTrue(ts.contains("id="));
        assertTrue(ts.contains("fullName="));
        assertTrue(ts.contains("email="));
        assertTrue(ts.contains("phoneNumber="));
    }

    @Test
    void builder_equals_hashCode_and_inequality() {
        GetUserResponse a = GetUserResponse.builder()
                .id(1L)
                .fullName("A")
                .email("a@uoc.com")
                .phoneNumber("111")
                .build();

        GetUserResponse b = GetUserResponse.builder()
                .id(1L)
                .fullName("A")
                .email("a@uoc.com")
                .phoneNumber("111")
                .build();

        GetUserResponse c = GetUserResponse.builder()
                .id(2L)
                .fullName("B")
                .email("b@uoc.com")
                .phoneNumber("222")
                .build();

        // equality and hashCode
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
        assertNotEquals(a.hashCode(), c.hashCode());

        // reflexive, null and different type checks
        assertEquals(a, a);
        assertNotEquals(null, a);
        assertNotEquals("some string", a);

        // toString includes key parts
        String ts = a.toString();
        assertTrue(ts.contains("id=") && ts.contains("fullName=") && ts.contains("email="));
    }

    @Test
    void setters_change_values_and_equality_reflects_changes() {
        GetUserResponse r1 = new GetUserResponse();
        r1.setId(5L);
        r1.setFullName("X");
        r1.setEmail("x@uoc.com");
        r1.setPhoneNumber("000");

        GetUserResponse r2 = new GetUserResponse(5L, "X", "x@uoc.com", "000");
        assertEquals(r1, r2);

        // mutate r1 and verify inequality
        r1.setEmail("changed@uoc.com");
        assertNotEquals(r1, r2);
    }
}
