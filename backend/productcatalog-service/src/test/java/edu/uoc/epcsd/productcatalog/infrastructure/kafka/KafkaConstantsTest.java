package edu.uoc.epcsd.productcatalog.infrastructure.kafka;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class KafkaConstantsTest {

    @Test
    void constantsHaveExpectedValues() {
        assertEquals(".", KafkaConstants.SEPARATOR);
        assertEquals("product", KafkaConstants.PRODUCT_TOPIC);
        assertEquals("unit_available", KafkaConstants.UNIT_AVAILABLE);
    }

    @Test
    void utilityClassIsFinal_andConstructorCovered() throws Exception {
        // class should be final
        assertTrue(Modifier.isFinal(KafkaConstants.class.getModifiers()));

        // inspect declared constructors
        Constructor<?>[] ctors = KafkaConstants.class.getDeclaredConstructors();
        assertEquals(1, ctors.length, "expected exactly one declared constructor");

        Constructor<?> ctor = ctors[0];
        assertEquals(0, ctor.getParameterCount(), "constructor should be no-arg");
        assertFalse(ctor.isSynthetic(), "constructor should not be synthetic");

        // invoke the constructor via reflection to cover the private/no-arg constructor line
        ctor.setAccessible(true);
        Object instance = ctor.newInstance();
        assertNotNull(instance);
        assertEquals(KafkaConstants.class, instance.getClass());
    }
}
