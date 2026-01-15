package edu.uoc.epcsd.rental.infrastructure.repository.rest;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GetItemResponseTest {

    @Test
    void noArgsConstructor_setters_getters_and_toString() {
        GetItemResponse r = new GetItemResponse();

        // defaults
        assertNull(r.getSerialNumber());
        assertNull(r.getStatus());
        assertNull(r.getProductId());

        // setters
        r.setSerialNumber("SN-001");
        r.setStatus("OPERATIONAL");
        r.setProductId(99L);

        // getters
        assertEquals("SN-001", r.getSerialNumber());
        assertEquals("OPERATIONAL", r.getStatus());
        assertEquals(99L, r.getProductId());

        // toString should include field names/values
        String s = r.toString();
        assertTrue(s.contains("serialNumber="));
        assertTrue(s.contains("status="));
        assertTrue(s.contains("productId="));
    }

    @Test
    void allArgsConstructor_assigns_fields() {
        GetItemResponse r = new GetItemResponse("SN-2", "MAINTENANCE", 5L);

        assertEquals("SN-2", r.getSerialNumber());
        assertEquals("MAINTENANCE", r.getStatus());
        assertEquals(5L, r.getProductId());
    }

    @Test
    void builder_builds_expected_instance() {
        GetItemResponse r = GetItemResponse.builder()
                .serialNumber("B-1")
                .status("OPERATIONAL")
                .productId(7L)
                .build();

        assertEquals("B-1", r.getSerialNumber());
        assertEquals("OPERATIONAL", r.getStatus());
        assertEquals(7L, r.getProductId());
    }

    @Test
    void isOperational_returns_true_for_case_insensitive_operational() {
        GetItemResponse a = GetItemResponse.builder().status("OPERATIONAL").build();
        GetItemResponse b = GetItemResponse.builder().status("operational").build();
        GetItemResponse c = GetItemResponse.builder().status("Operational").build();

        assertTrue(a.isOperational());
        assertTrue(b.isOperational());
        assertTrue(c.isOperational());
    }

    @Test
    void isOperational_returns_false_for_null_or_other_statuses() {
        GetItemResponse a = GetItemResponse.builder().status(null).build();
        GetItemResponse b = GetItemResponse.builder().status("DOWN").build();
        GetItemResponse c = new GetItemResponse(); // status null

        assertFalse(a.isOperational());
        assertFalse(b.isOperational());
        assertFalse(c.isOperational());
    }

    @Test
    void equals_and_hashCode_and_notEquals_behaviour() {
        GetItemResponse a = GetItemResponse.builder()
                .serialNumber("S1")
                .status("OPERATIONAL")
                .productId(1L)
                .build();
        GetItemResponse b = GetItemResponse.builder()
                .serialNumber("S1")
                .status("OPERATIONAL")
                .productId(1L)
                .build();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // change a field -> not equal
        b.setStatus("MAINTENANCE");
        assertNotEquals(a, b);

        // null and different type comparisons
        assertNotEquals(null, a);
        assertNotEquals(new Object(), a);
    }
}
