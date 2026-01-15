package edu.uoc.epcsd.productcatalog.domain;

import org.junit.jupiter.api.Test;

import javax.validation.constraints.NotNull;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class ItemTest {

    @Test
    void noArgsConstructor_and_setters_getters_and_defaultStatus() {
        Item item = new Item(); // no-args constructor
        // field initializers (including Builder.Default) should have run
        assertNotNull(item.getStatus(), "status should be initialized by field initializer");
        assertEquals(ItemStatus.OPERATIONAL, item.getStatus());

        // use setters and getters
        item.setSerialNumber("SN-000");
        item.setProductId(11L);
        item.setStatus(ItemStatus.NON_OPERATIONAL);

        assertEquals("SN-000", item.getSerialNumber());
        assertEquals(Long.valueOf(11L), item.getProductId());
        assertEquals(ItemStatus.NON_OPERATIONAL, item.getStatus());
    }

    @Test
    void allArgsConstructor_setsAllFields() {
        Item item = new Item("S-A", ItemStatus.NON_OPERATIONAL, 22L);
        assertEquals("S-A", item.getSerialNumber());
        assertEquals(ItemStatus.NON_OPERATIONAL, item.getStatus());
        assertEquals(Long.valueOf(22L), item.getProductId());
    }

    @Test
    void builder_defaultStatus_and_overrideStatus() {
        // builder without setting status -> should use Builder.Default value
        Item builtDefault = Item.builder()
                .serialNumber("B-1")
                .productId(33L)
                .build();

        assertEquals("B-1", builtDefault.getSerialNumber());
        assertEquals(Long.valueOf(33L), builtDefault.getProductId());
        assertEquals(ItemStatus.OPERATIONAL, builtDefault.getStatus(), "builder should apply default status");

        // builder with explicit status should override default
        Item builtExplicit = Item.builder()
                .serialNumber("B-2")
                .productId(44L)
                .status(ItemStatus.NON_OPERATIONAL)
                .build();

        assertEquals(ItemStatus.NON_OPERATIONAL, builtExplicit.getStatus());
    }

    @Test
    void equals_hashCode_and_toString_behavior() {
        Item a = Item.builder().serialNumber("E-1").productId(1L).status(ItemStatus.OPERATIONAL).build();
        Item b = Item.builder().serialNumber("E-1").productId(1L).status(ItemStatus.OPERATIONAL).build();
        Item c = Item.builder().serialNumber("E-2").productId(1L).status(ItemStatus.OPERATIONAL).build();

        // equals and hashCode for equal objects
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // different serial -> not equal
        assertNotEquals(a, c);

        // not equal to null
        assertNotEquals(null, a);

        // toString contains type name and field values
        String ts = a.toString();
        assertTrue(ts.contains("Item"), "toString should include class name or Lombok representation");
        assertTrue(ts.contains("E-1"));
    }

    @Test
    void validation_annotations_present_on_fields() throws NoSuchFieldException {
        Field serialField = Item.class.getDeclaredField("serialNumber");
        Field statusField = Item.class.getDeclaredField("status");
        Field productField = Item.class.getDeclaredField("productId");

        assertTrue(serialField.isAnnotationPresent(NotNull.class), "serialNumber should be annotated with @NotNull");
        assertTrue(statusField.isAnnotationPresent(NotNull.class), "status should be annotated with @NotNull");
        assertTrue(productField.isAnnotationPresent(NotNull.class), "productId should be annotated with @NotNull");
    }
}
