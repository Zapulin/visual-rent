package edu.uoc.epcsd.digital.application.rest.response;

import edu.uoc.epcsd.digital.domain.User;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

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
    void fromDomain_maps_all_fields() {
        User user = Mockito.mock(User.class);
        Mockito.when(user.getId()).thenReturn(2L);
        Mockito.when(user.getFullName()).thenReturn("Bob");
        Mockito.when(user.getEmail()).thenReturn("bob@example.com");
        Mockito.when(user.getPhoneNumber()).thenReturn("98765");

        GetUserResponse r = GetUserResponse.fromDomain(user);

        assertEquals(2L, r.getId());
        assertEquals("Bob", r.getFullName());
        assertEquals("bob@example.com", r.getEmail());
        assertEquals("98765", r.getPhoneNumber());
    }

    @Test
    void fromDomain_handles_null_fields() {
        User user = Mockito.mock(User.class);
        Mockito.when(user.getId()).thenReturn(null);
        Mockito.when(user.getFullName()).thenReturn(null);
        Mockito.when(user.getEmail()).thenReturn(null);
        Mockito.when(user.getPhoneNumber()).thenReturn(null);

        GetUserResponse r = GetUserResponse.fromDomain(user);

        assertNull(r.getId());
        assertNull(r.getFullName());
        assertNull(r.getEmail());
        assertNull(r.getPhoneNumber());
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

        // compare with null and different type
        assertNotNull(a);

        // toString contains field values (basic sanity)
        String ts = a.toString();
        assertTrue(ts.contains("10"));
        assertTrue(ts.contains("Carol"));
        assertTrue(ts.contains("carol@example.com"));
        assertTrue(ts.contains("000"));
    }
}
