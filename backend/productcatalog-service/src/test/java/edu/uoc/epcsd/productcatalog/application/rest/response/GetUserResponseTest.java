package edu.uoc.epcsd.productcatalog.application.rest.response;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GetUserResponseTest {

    @Test
    void noArgsConstructor_settersAndGetters_work() {
        GetUserResponse r = new GetUserResponse();
        r.setId(1L);
        r.setFullName("John Doe");
        r.setEmail("john@example.com");
        r.setPhoneNumber("555-0100");

        assertEquals(1L, r.getId());
        assertEquals("John Doe", r.getFullName());
        assertEquals("john@example.com", r.getEmail());
        assertEquals("555-0100", r.getPhoneNumber());
    }

    @Test
    void allArgsConstructor_getters_work() {
        GetUserResponse r = new GetUserResponse(2L, "Jane Roe", "jane@example.com", "555-0200");

        assertEquals(2L, r.getId());
        assertEquals("Jane Roe", r.getFullName());
        assertEquals("jane@example.com", r.getEmail());
        assertEquals("555-0200", r.getPhoneNumber());
    }

    @Test
    void builder_and_toString_work() {
        GetUserResponse r = GetUserResponse.builder()
                .id(3L)
                .fullName("Alice")
                .email("alice@example.com")
                .phoneNumber("555-0300")
                .build();

        String s = r.toString();
        assertNotNull(s);
        assertTrue(s.contains("fullName=Alice"));
        assertTrue(s.contains("email=alice@example.com"));
    }

    @Test
    void equals_hashCode_and_edgeCases() {
        GetUserResponse a = new GetUserResponse(10L, "X", "x@example.com", "000");
        GetUserResponse b = new GetUserResponse(10L, "X", "x@example.com", "000");

        // symmetric / different instances with same data
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // different field -> not equal
        GetUserResponse c = new GetUserResponse(11L, "X", "x@example.com", "000");
        assertNotEquals(a, c);

        // null and different class
        assertNotEquals(null, a);
        assertNotEquals("a string", a);
    }

    @Test
    void nullFields_areHandledInEqualsAndHashCode() {
        GetUserResponse a = new GetUserResponse(null, null, null, null);
        GetUserResponse b = new GetUserResponse();

        // both have null fields -> considered equal
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }
}
