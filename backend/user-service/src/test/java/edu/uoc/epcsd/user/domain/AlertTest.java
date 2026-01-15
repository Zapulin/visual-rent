package edu.uoc.epcsd.user.domain;

import org.junit.jupiter.api.Test;

import javax.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.lang.reflect.Field;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AlertTest {

    @Test
    void constructors_builder_getters_setters_and_toString() {
        LocalDate from = LocalDate.of(2024, 1, 1);
        LocalDate to = LocalDate.of(2024, 1, 31);

        // all-args constructor (order: id, from, to, productId, userId)
        Alert a1 = new Alert(1L, from, to, 10L, 20L);
        assertEquals(1L, a1.getId());
        assertEquals(from, a1.getFrom());
        assertEquals(to, a1.getTo());
        assertEquals(10L, a1.getProductId());
        assertEquals(20L, a1.getUserId());

        // no-args + setters
        Alert a2 = new Alert();
        a2.setId(2L);
        a2.setFrom(from);
        a2.setTo(to);
        a2.setProductId(11L);
        a2.setUserId(21L);
        assertEquals(2L, a2.getId());
        assertEquals(11L, a2.getProductId());
        assertEquals(21L, a2.getUserId());

        // builder
        Alert a3 = Alert.builder()
                .id(3L)
                .from(from)
                .to(to)
                .productId(12L)
                .userId(22L)
                .build();
        assertEquals(3L, a3.getId());
        assertEquals(12L, a3.getProductId());
        assertEquals(22L, a3.getUserId());

        // toString contains some field values
        String ts = a3.toString();
        assertTrue(ts.contains("id"));
        assertTrue(ts.contains("3"));
    }

    @Test
    void equals_hashCode_and_negative_cases() {
        LocalDate from = LocalDate.of(2024, 2, 1);
        LocalDate to = LocalDate.of(2024, 2, 2);

        Alert x1 = Alert.builder().id(100L).from(from).to(to).productId(5L).userId(6L).build();
        Alert x2 = new Alert(100L, from, to, 5L, 6L);

        assertEquals(x1, x2);
        assertEquals(x1.hashCode(), x2.hashCode());

        // different id -> not equal
        Alert diff = Alert.builder().id(101L).from(from).to(to).productId(5L).userId(6L).build();
        assertNotEquals(x1, diff);

        // null
        assertNotNull(x1);
    }

    @Test
    void field_annotations_present_and_patterns() throws Exception {
        Class<Alert> cls = Alert.class;

        // check @NotNull present on expected fields
        for (String name : new String[] { "id", "from", "to", "productId", "userId" }) {
            Field f = cls.getDeclaredField(name);
            assertNotNull(f.getAnnotation(NotNull.class), "Field " + name + " should have @NotNull");
        }

        // check JsonFormat pattern on 'from' and 'to'
        Field fromField = cls.getDeclaredField("from");
        JsonFormat jfFrom = fromField.getAnnotation(JsonFormat.class);
        assertNotNull(jfFrom);
        assertEquals("dd-MM-yyyy", jfFrom.pattern());

        Field toField = cls.getDeclaredField("to");
        JsonFormat jfTo = toField.getAnnotation(JsonFormat.class);
        assertNotNull(jfTo);
        assertEquals("dd-MM-yyyy", jfTo.pattern());
    }
}
