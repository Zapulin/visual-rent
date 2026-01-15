package edu.uoc.epcsd.digital.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DigitalStatusTest {

    @Test
    void values_names_and_ordinals_are_expected() {
        DigitalStatus[] vals = DigitalStatus.values();
        assertEquals(3, vals.length);

        assertEquals("AVAILABLE", vals[0].name());
        assertEquals(0, vals[0].ordinal());

        assertEquals("NOT_AVAILABLE", vals[1].name());
        assertEquals(1, vals[1].ordinal());

        assertEquals("REVIEW_PENDING", vals[2].name());
        assertEquals(2, vals[2].ordinal());
    }

    @Test
    void valueOf_returns_expected_constants_and_invalid_throws() {
        assertSame(DigitalStatus.AVAILABLE, DigitalStatus.valueOf("AVAILABLE"));
        assertSame(DigitalStatus.NOT_AVAILABLE, DigitalStatus.valueOf("NOT_AVAILABLE"));
        assertSame(DigitalStatus.REVIEW_PENDING, DigitalStatus.valueOf("REVIEW_PENDING"));

        // invalid name should throw
        assertThrows(IllegalArgumentException.class, () -> DigitalStatus.valueOf("UNKNOWN"));
    }

    @Test
    void toString_equals_name_and_hashcode_and_compareTo_behave() {
        DigitalStatus a = DigitalStatus.AVAILABLE;
        DigitalStatus b = DigitalStatus.NOT_AVAILABLE;
        DigitalStatus c = DigitalStatus.AVAILABLE;

        // toString defaults to name()
        assertEquals(a.name(), a.toString());

        // equality and hashCode
        assertEquals(a, c);
        assertEquals(a.hashCode(), c.hashCode());
        assertNotEquals(a, b);

        // compareTo ordering (based on ordinal)
        assertTrue(a.compareTo(b) < 0);
        assertTrue(b.compareTo(a) > 0);
        assertEquals(0, a.compareTo(c));
    }

    @Test
    void switch_over_all_constants_executes_expected_branches() {
        assertEquals("got-available", branchFor(DigitalStatus.AVAILABLE));
        assertEquals("got-not-available", branchFor(DigitalStatus.NOT_AVAILABLE));
        assertEquals("got-review-pending", branchFor(DigitalStatus.REVIEW_PENDING));
    }

    private String branchFor(DigitalStatus status) {
        switch (status) {
            case AVAILABLE:
                return "got-available";
            case NOT_AVAILABLE:
                return "got-not-available";
            case REVIEW_PENDING:
                return "got-review-pending";
            default:
                // defensive branch (never reached) to show exhaustiveness
                throw new IllegalStateException("Unexpected value: " + status);
        }
    }
}
