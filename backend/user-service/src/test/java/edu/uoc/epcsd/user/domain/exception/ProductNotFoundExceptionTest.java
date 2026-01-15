package edu.uoc.epcsd.user.domain.exception;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class ProductNotFoundExceptionTest {

    @Test
    void constructor_sets_message_and_inheritance() {
        ProductNotFoundException ex = new ProductNotFoundException(123L);
        assertEquals("Product with id '123' not found", ex.getMessage());
        assertInstanceOf(DomainException.class, ex);
        assertInstanceOf(RuntimeException.class, ex);
        assertNull(ex.getCause());
    }

    @Test
    void constructor_with_null_id_includes_null_text() {
        ProductNotFoundException ex = new ProductNotFoundException(null);
        assertEquals("Product with id 'null' not found", ex.getMessage());
    }

    @Test
    void serialVersionUID_field_exists_and_is_one() throws NoSuchFieldException, IllegalAccessException {
        Field f = ProductNotFoundException.class.getDeclaredField("serialVersionUID");
        f.setAccessible(true);
        long uid = f.getLong(null);
        assertEquals(1L, uid);
    }

    @Test
    void serialization_roundtrip_preserves_message() throws Exception {
        ProductNotFoundException original = new ProductNotFoundException(55L);

        byte[] bytes;
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(original);
            oos.flush();
            bytes = baos.toByteArray();
        }

        ProductNotFoundException deserialized;
        try (ByteArrayInputStream bais = new ByteArrayInputStream(bytes);
             ObjectInputStream ois = new ObjectInputStream(bais)) {
            Object obj = ois.readObject();
            assertInstanceOf(ProductNotFoundException.class, obj);
            deserialized = (ProductNotFoundException) obj;
        }

        assertEquals("Product with id '55' not found", deserialized.getMessage());
    }
}
