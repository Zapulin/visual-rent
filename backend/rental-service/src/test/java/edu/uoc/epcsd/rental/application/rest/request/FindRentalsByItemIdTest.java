package edu.uoc.epcsd.rental.application.rest.request;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class FindRentalsByItemIdTest {

    @Test
    void allArgsConstructor_and_getter_returnValue() {
        FindRentalsByItemId req = new FindRentalsByItemId(123L);
        assertNotNull(req);
        assertEquals(123L, req.getItemId());
    }

    @Test
    void constructor_allowsNull_and_getterReturnsNull() {
        FindRentalsByItemId req = new FindRentalsByItemId(null);
        assertNull(req.getItemId());
    }

    @Test
    void field_itemId_isPrivateFinal_and_holdsValue() throws Exception {
        FindRentalsByItemId req = new FindRentalsByItemId(777L);

        Field f = FindRentalsByItemId.class.getDeclaredField("itemId");
        int mods = f.getModifiers();
        assertTrue(Modifier.isPrivate(mods), "itemId should be private");
        assertTrue(Modifier.isFinal(mods), "itemId should be final");
        assertEquals(Long.class, f.getType(), "itemId should be of type Long");

        f.setAccessible(true);
        Object val = f.get(req);
        assertTrue(val instanceof Long);
        assertEquals(777L, ((Long) val).longValue());
    }
}
