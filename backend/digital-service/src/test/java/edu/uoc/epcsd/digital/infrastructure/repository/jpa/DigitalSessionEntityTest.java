package edu.uoc.epcsd.digital.infrastructure.repository.jpa;

import edu.uoc.epcsd.digital.domain.DigitalSession;
import edu.uoc.epcsd.digital.domain.DigitalStatus;
import org.junit.jupiter.api.Test;

import javax.persistence.Entity;

import static org.junit.jupiter.api.Assertions.*;

class DigitalSessionEntityTest {

    @Test
    void builder_default_status_is_available() {
        DigitalSessionEntity e = DigitalSessionEntity.builder().build();
        assertSame(DigitalStatus.AVAILABLE, e.getStatus(), "builder should apply @Builder.Default for status");
    }

    @Test
    void fromDomain_returns_null_when_input_null() {
        assertNull(DigitalSessionEntity.fromDomain(null));
    }

    @Test
    void fromDomain_maps_all_fields_and_preserves_status() {
        DigitalSession domain = DigitalSession.builder()
                .id(10L)
                .email("u@x")
                .description("desc")
                .status(DigitalStatus.NOT_AVAILABLE)
                .build();

        DigitalSessionEntity e = DigitalSessionEntity.fromDomain(domain);
        assertNotNull(e);
        assertEquals(10L, e.getId());
        assertEquals("u@x", e.getEmail());
        assertEquals("desc", e.getDescription());
        assertSame(DigitalStatus.NOT_AVAILABLE, e.getStatus());
    }

    @Test
    void fromDomain_with_null_status_results_in_null_status_on_entity() {
        DigitalSession domain = DigitalSession.builder()
                .id(11L)
                .email("null@status")
                .description("d")
                .status(null)
                .build();

        DigitalSessionEntity e = DigitalSessionEntity.fromDomain(domain);
        assertNotNull(e);
        assertNull(e.getStatus(), "explicit null status in domain should be preserved (override default)");
    }

    @Test
    void toDomain_maps_fields_and_status() {
        DigitalSessionEntity e = DigitalSessionEntity.builder()
                .id(33L)
                .email("to@domain")
                .description("toDomainDesc")
                .status(DigitalStatus.REVIEW_PENDING)
                .build();

        DigitalSession d = e.toDomain();
        assertNotNull(d);
        assertEquals(33L, d.getId());
        assertEquals("to@domain", d.getEmail());
        assertEquals("toDomainDesc", d.getDescription());
        assertSame(DigitalStatus.REVIEW_PENDING, d.getStatus());
    }

    @Test
    void toDomain_handles_null_status() {
        DigitalSessionEntity e = DigitalSessionEntity.builder()
                .id(44L)
                .email("null@stat")
                .description("noStatus")
                .status(null)
                .build();

        DigitalSession d = e.toDomain();
        assertNotNull(d);
        assertNull(d.getStatus());
    }

    @Test
    void class_has_entity_annotation_with_expected_name() {
        Entity anot = DigitalSessionEntity.class.getAnnotation(Entity.class);
        assertNotNull(anot, "DigitalSessionEntity should be annotated with @Entity");
        assertEquals("digitalsession", anot.name());
    }
}
