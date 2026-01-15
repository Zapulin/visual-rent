package edu.uoc.epcsd.productcatalog.infrastructure.kafka;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class ProductMessageTest {

    @Test
    void constructor_and_getter_work() {
        Long id = 42L;
        ProductMessage m = new ProductMessage(id);

        assertEquals(id, m.getProductId());
    }

    @Test
    void builder_and_toString_work() {
        ProductMessage m = ProductMessage.builder()
                .productId(100L)
                .build();

        assertEquals(Long.valueOf(100L), m.getProductId());
        String s = m.toString();
        assertNotNull(s);
        assertTrue(s.contains("productId=100"));
    }

    @Test
    void equals_and_hashCode_with_same_values() {
        ProductMessage a = new ProductMessage(7L);
        ProductMessage b = ProductMessage.builder().productId(7L).build();

        // symmetric / different instances same data
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void equals_and_hashCode_with_different_values_and_types() {
        ProductMessage a = new ProductMessage(1L);
        ProductMessage c = new ProductMessage(2L);

        assertNotEquals(a, c);
        assertNotEquals(null, a);
    }

    @Test
    void null_productId_is_handled_in_equals_and_hashCode() {
        ProductMessage a = new ProductMessage(null);
        ProductMessage b = ProductMessage.builder().productId(null).build();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNull(a.getProductId());
    }

    @Test
    void class_is_final_and_no_setter_generated_for_final_field() {
        // class should be final
        assertTrue(Modifier.isFinal(ProductMessage.class.getModifiers()));

        // ensure no setter exists for the final field
        assertThrows(NoSuchMethodException.class,
                () -> ProductMessage.class.getDeclaredMethod("setProductId", Long.class));
    }
}
