package edu.uoc.epcsd.digital.infrastructure.repository.jpa;

import edu.uoc.epcsd.digital.domain.DigitalItem;
import edu.uoc.epcsd.digital.domain.DigitalStatus;
import org.junit.jupiter.api.Test;

import javax.persistence.Entity;

import static org.junit.jupiter.api.Assertions.*;

class DigitalItemEntityTest {

    @Test
    void builder_default_status_is_available() {
        DigitalItemEntity e = DigitalItemEntity.builder().build();
        assertSame(DigitalStatus.AVAILABLE, e.getStatus(), "builder should apply @Builder.Default for status");
    }

    @Test
    void fromDomain_returns_null_when_input_null() {
        assertNull(DigitalItemEntity.fromDomain(null));
    }

    @Test
    void fromDomain_maps_all_fields_and_preserves_status() {
        DigitalItem domain = DigitalItem.builder()
                .id(10L)
                .digitalsessionid(20L)
                .description("desc")
                .lat(100L)
                .lon(200L)
                .link("http://x")
                .status(DigitalStatus.NOT_AVAILABLE)
                .build();

        DigitalItemEntity e = DigitalItemEntity.fromDomain(domain);
        assertNotNull(e);
        assertEquals(10L, e.getId());
        assertEquals("desc", e.getDescription());
        assertEquals(100L, e.getLat());
        assertEquals(200L, e.getLon());
        assertEquals("http://x", e.getLink());
        assertSame(DigitalStatus.NOT_AVAILABLE, e.getStatus());
        // fromDomain does not set the DigitalSession entity reference
        assertNull(e.getDigitalSession());
    }

    @Test
    void fromDomain_with_null_status_results_in_null_status_on_entity() {
        DigitalItem domain = DigitalItem.builder()
                .id(11L)
                .digitalsessionid(21L)
                .description("d")
                .lat(1L)
                .lon(2L)
                .link("l")
                .status(null)
                .build();

        DigitalItemEntity e = DigitalItemEntity.fromDomain(domain);
        assertNotNull(e);
        assertNull(e.getStatus(), "explicit null status in domain should be preserved (override default)");
    }

    @Test
    void toDomain_maps_fields_and_uses_digitalSession_id() {
        DigitalItemEntity e = DigitalItemEntity.builder()
                .id(33L)
                .description("toDomainDesc")
                .lat(3L)
                .lon(4L)
                .link("link33")
                .status(DigitalStatus.REVIEW_PENDING)
                .build();

        DigitalSessionEntity session = new DigitalSessionEntity();
        session.setId(77L);
        e.setDigitalSession(session);

        DigitalItem d = e.toDomain();
        assertNotNull(d);
        assertEquals(33L, d.getId());
        assertEquals("toDomainDesc", d.getDescription());
        assertEquals(3L, d.getLat());
        assertEquals(4L, d.getLon());
        assertEquals("link33", d.getLink());
        assertSame(DigitalStatus.REVIEW_PENDING, d.getStatus());
        // ensure session id is propagated to domain
        assertEquals(77L, d.getDigitalsessionid());
    }

    @Test
    void toDomain_throws_when_digitalSession_missing() {
        DigitalItemEntity e = DigitalItemEntity.builder()
                .id(44L)
                .description("noSession")
                .lat(5L)
                .lon(6L)
                .link("ls")
                .build();

        // digitalSession is not set -> NPE when calling toDomain
        assertThrows(NullPointerException.class, e::toDomain);
    }

    @Test
    void class_has_entity_annotation_with_expected_name() {
        Entity anot = DigitalItemEntity.class.getAnnotation(Entity.class);
        assertNotNull(anot, "DigitalItemEntity should be annotated with @Entity");
        assertEquals("digitalitem", anot.name());
    }
}
