package edu.uoc.epcsd.notification.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class NotificationEntityTest {

    @Test
    void defaultConstructorInitializesDefaults() {
        Instant before = Instant.now();
        NotificationEntity n = new NotificationEntity();
        Instant after = Instant.now();

        assertNull(n.getId());
        assertNull(n.getUserId());
        assertNull(n.getMessage());
        assertNull(n.getType());
        assertFalse(n.isRead(), "default read should be false");
        assertNotNull(n.getCreatedAt(), "createdAt must be set");

        // createdAt should be between before and after
        assertFalse(n.getCreatedAt().isBefore(before), "createdAt should not be before construction start");
        assertFalse(n.getCreatedAt().isAfter(after), "createdAt should not be after construction end");
    }

    @Test
    void parameterizedConstructorSetsFields() {
        NotificationEntity n = new NotificationEntity(123L, "hello", "TYPE_A");

        assertNull(n.getId());
        assertEquals(123L, n.getUserId());
        assertEquals("hello", n.getMessage());
        assertEquals("TYPE_A", n.getType());
        assertFalse(n.isRead());
        assertNotNull(n.getCreatedAt());
    }

    @Test
    void settersAndGettersWork() {
        NotificationEntity n = new NotificationEntity();

        n.setUserId(20L);
        n.setMessage("msg");
        n.setType("TYPE_B");
        n.setRead(true);

        Instant custom = Instant.parse("2020-01-01T00:00:00Z");
        n.setCreatedAt(custom);

        assertEquals(20L, n.getUserId());
        assertEquals("msg", n.getMessage());
        assertEquals("TYPE_B", n.getType());
        assertTrue(n.isRead());
        assertEquals(custom, n.getCreatedAt());
    }
}
