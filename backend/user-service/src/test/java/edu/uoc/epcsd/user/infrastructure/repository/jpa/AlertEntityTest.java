package edu.uoc.epcsd.user.infrastructure.repository.jpa;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.junit.jupiter.api.Test;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import java.lang.reflect.Field;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AlertEntityTest {

    @Test
    void fromDomain_returns_null_when_input_is_null() {
        assertNull(AlertEntity.fromDomain(null));
    }

    @Test
    void fromDomain_maps_fields_and_leaves_user_null() {
        LocalDate from = LocalDate.of(2024, 3, 1);
        LocalDate to = LocalDate.of(2024, 3, 31);

        edu.uoc.epcsd.user.domain.Alert domain = edu.uoc.epcsd.user.domain.Alert.builder()
                .id(5L)
                .from(from)
                .to(to)
                .productId(42L)
                .userId(9L)
                .build();

        AlertEntity entity = AlertEntity.fromDomain(domain);

        assertNotNull(entity);
        assertEquals(5L, entity.getId());
        assertEquals(from, entity.getFrom());
        assertEquals(to, entity.getTo());
        assertEquals(42L, entity.getProductId());
        // fromDomain does not set the user field
        assertNull(entity.getUser());
    }

    @Test
    void toDomain_maps_fields_including_user_id() {
        LocalDate from = LocalDate.of(2025, 1, 1);
        LocalDate to = LocalDate.of(2025, 1, 31);

        UserEntity user = new UserEntity();
        user.setId(99L);

        AlertEntity entity = AlertEntity.builder()
                .id(7L)
                .from(from)
                .to(to)
                .productId(123L)
                .user(user)
                .build();

        edu.uoc.epcsd.user.domain.Alert domain = entity.toDomain();

        assertNotNull(domain);
        assertEquals(7L, domain.getId());
        assertEquals(from, domain.getFrom());
        assertEquals(to, domain.getTo());
        assertEquals(123L, domain.getProductId());
        assertEquals(99L, domain.getUserId());
    }

    @Test
    void equals_and_hashCode_depend_on_id_only() {
        LocalDate from = LocalDate.of(2024, 4, 1);
        LocalDate to = LocalDate.of(2024, 4, 2);

        AlertEntity a1 = AlertEntity.builder()
                .id(100L)
                .from(from)
                .to(to)
                .productId(1L)
                .build();

        AlertEntity a2 = AlertEntity.builder()
                .id(100L)
                .from(from.plusDays(1)) // different value but same id
                .to(to)
                .productId(2L)
                .build();

        AlertEntity different = AlertEntity.builder()
                .id(101L)
                .from(from)
                .to(to)
                .productId(1L)
                .build();

        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());

        assertNotEquals(a1, different);
        assertNotEquals(a1.hashCode(), different.hashCode());
    }

    @Test
    void field_annotations_present_and_properties_checked_via_reflection() throws Exception {
        Class<AlertEntity> cls = AlertEntity.class;

        Field idField = cls.getDeclaredField("id");
        assertNotNull(idField.getAnnotation(Id.class), "id should have @Id");
        assertNotNull(idField.getAnnotation(GeneratedValue.class), "id should have @GeneratedValue");

        Field fromField = cls.getDeclaredField("from");
        Column colFrom = fromField.getAnnotation(Column.class);
        assertNotNull(colFrom, "from should have @Column");
        assertEquals("`from`", colFrom.name());
        assertFalse(colFrom.nullable());
        assertEquals("DATE", colFrom.columnDefinition());

        JsonFormat jfFrom = fromField.getAnnotation(JsonFormat.class);
        assertNotNull(jfFrom, "from should have @JsonFormat");
        assertEquals("dd-MM-yyyy", jfFrom.pattern());

        Field toField = cls.getDeclaredField("to");
        Column colTo = toField.getAnnotation(Column.class);
        assertNotNull(colTo, "to should have @Column");
        assertEquals("`to`", colTo.name());
        assertFalse(colTo.nullable());
        assertEquals("DATE", colTo.columnDefinition());

        JsonFormat jfTo = toField.getAnnotation(JsonFormat.class);
        assertNotNull(jfTo, "to should have @JsonFormat");
        assertEquals("dd-MM-yyyy", jfTo.pattern());

        Field productField = cls.getDeclaredField("productId");
        Column colProduct = productField.getAnnotation(Column.class);
        assertNotNull(colProduct, "productId should have @Column");
        assertEquals("productId", colProduct.name());
        assertFalse(colProduct.nullable());

        Field userField = cls.getDeclaredField("user");
        assertNotNull(userField.getAnnotation(ManyToOne.class), "user should have @ManyToOne");
    }
}
