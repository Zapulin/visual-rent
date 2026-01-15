package edu.uoc.epcsd.rental.application.rest.request;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class FindRentalsByUserIdTest {

    @Test
    void allArgsConstructor_and_getter_returnValue() {
        FindRentalsByUserId req = new FindRentalsByUserId(123L);
        assertNotNull(req);
        assertEquals(123L, req.getUserId());
    }

    @Test
    void constructor_allowsNull_and_getterReturnsNull() {
        FindRentalsByUserId req = new FindRentalsByUserId(null);
        assertNull(req.getUserId());
    }

    @Test
    void field_userId_isPrivateFinal_and_holdsValue() throws Exception {
        FindRentalsByUserId req = new FindRentalsByUserId(777L);

        Field f = FindRentalsByUserId.class.getDeclaredField("userId");
        int mods = f.getModifiers();
        assertTrue(Modifier.isPrivate(mods), "userId should be private");
        assertTrue(Modifier.isFinal(mods), "userId should be final");
        assertEquals(Long.class, f.getType(), "userId should be of type Long");

        f.setAccessible(true);
        Object val = f.get(req);
        assertTrue(val instanceof Long);
        assertEquals(777L, ((Long) val).longValue());
    }
}
