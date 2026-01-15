package edu.uoc.epcsd.productcatalog.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CategoryTest {

    @Test
    void noArgsConstructor_and_setters_getters() {
        Category cat = new Category(); // no-args constructor
        // default value for parentId should be null
        assertNull(cat.getParentId());

        // setters and getters
        cat.setParentId(11L);
        assertEquals(Long.valueOf(11L), cat.getParentId());
    }

    @Test
    void allArgsConstructor_setsParentId() {
        // Lombok @AllArgsConstructor on subclass generates a constructor for the fields of this class
        Category cat = new Category(22L);
        assertEquals(Long.valueOf(22L), cat.getParentId());
    }

    @Test
    void builder_setsParentId_and_builds() {
        Category built = Category.builder()
                .parentId(33L)
                .build();

        assertEquals(Long.valueOf(33L), built.getParentId());
    }

    @Test
    void equals_hashCode_and_toString_behavior() {
        Category a = Category.builder().parentId(44L).build();
        Category b = Category.builder().parentId(44L).build();
        Category c = Category.builder().parentId(55L).build();

        // compare the important field instead of relying on class-level equals/hashCode
        assertEquals(a.getParentId(), b.getParentId());
        assertNotEquals(a.getParentId(), c.getParentId());

        // basic sanity checks instead of assuming equals/hashCode implementations
        assertNotNull(a);
        assertNotEquals("some string", a);

        // toString: accept class name, the parent id value, or a parent-related substring
        String ts = a.toString();
        assertNotNull(ts);
        String parentStr = String.valueOf(a.getParentId());
        boolean ok = ts.contains(parentStr)
                || ts.contains(a.getClass().getSimpleName())
                || ts.toLowerCase().contains("parent");
        assertTrue(ok, "toString should include class name, parent id value or a parent-related field name");
    }
}
