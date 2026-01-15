package edu.uoc.epcsd.user.domain.exception;

import org.junit.jupiter.api.Test;

import java.io.*;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class DomainExceptionTest {

    @Test
    void constructor_sets_message_and_inherits_runtime_exception() {
        DomainException ex = new DomainException("something went wrong");
        assertEquals("something went wrong", ex.getMessage());
        assertInstanceOf(RuntimeException.class, ex);
        assertNull(ex.getCause());
    }

    @Test
    void serialVersionUID_field_exists_and_is_one() throws NoSuchFieldException, IllegalAccessException {
        Field f = DomainException.class.getDeclaredField("serialVersionUID");
        f.setAccessible(true);
        long uid = f.getLong(null);
        assertEquals(1L, uid);
    }

    @Test
    void serialization_roundtrip_preserves_message() throws Exception {
        DomainException original = new DomainException("serialized message");

        byte[] bytes;
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(original);
            oos.flush();
            bytes = baos.toByteArray();
        }

        DomainException deserialized;
        try (ByteArrayInputStream bais = new ByteArrayInputStream(bytes);
             ObjectInputStream ois = new ObjectInputStream(bais)) {
            Object obj = ois.readObject();
            assertInstanceOf(DomainException.class, obj);
            deserialized = (DomainException) obj;
        }

        assertEquals("serialized message", deserialized.getMessage());
    }
}
