package edu.uoc.epcsd.notification.application.rest.dto;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class NotificationDtoTest {

    @Test
    void defaultConstructorInitializesToNullsAndFalse() {
        NotificationDto dto = new NotificationDto();

        assertNull(dto.getId(), "id should be null by default");
        assertNull(dto.getMessage(), "message should be null by default");
        assertNull(dto.getType(), "type should be null by default");
        assertFalse(dto.isRead(), "read should be false by default");
        assertNull(dto.getCreatedAt(), "createdAt should be null by default");
    }

    @Test
    void parameterizedConstructorPopulatesAllFields() {
        Instant now = Instant.now();
        NotificationDto dto = new NotificationDto(10L, "hello", "TYPE_X", true, now);

        assertEquals(10L, dto.getId());
        assertEquals("hello", dto.getMessage());
        assertEquals("TYPE_X", dto.getType());
        assertTrue(dto.isRead());
        assertEquals(now, dto.getCreatedAt());
    }

    @Test
    void settersAndGettersWorkCorrectly() {
        NotificationDto dto = new NotificationDto();

        dto.setId(5L);
        dto.setMessage("msg");
        dto.setType("T");
        dto.setRead(true);
        Instant created = Instant.parse("2021-01-01T00:00:00Z");
        dto.setCreatedAt(created);

        assertEquals(5L, dto.getId());
        assertEquals("msg", dto.getMessage());
        assertEquals("T", dto.getType());
        assertTrue(dto.isRead());
        assertEquals(created, dto.getCreatedAt());

        // change values again to cover setters changing state
        dto.setRead(false);
        dto.setMessage(null);
        dto.setType(null);
        dto.setId(null);
        dto.setCreatedAt(null);

        assertNull(dto.getId());
        assertNull(dto.getMessage());
        assertNull(dto.getType());
        assertFalse(dto.isRead());
        assertNull(dto.getCreatedAt());
    }
}
