package edu.uoc.epcsd.productcatalog.domain;

import org.junit.jupiter.api.Test;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class CatalogElementTest {

    /**
     * Concrete subclass to allow instantiation of the abstract CatalogElement
     * and to invoke the protected no-arg and all-arg constructors.
     */
    static class ConcreteCatalogElement extends CatalogElement {
        public ConcreteCatalogElement() {
            super();
        }

        public ConcreteCatalogElement(Long id, String name, String description) {
            super(id, name, description);
        }
    }

    @Test
    void noArgsConstructor_and_setters_getters() {
        ConcreteCatalogElement el = new ConcreteCatalogElement(); // uses protected no-arg via subclass
        // fields initialized to null by default
        assertNull(el.getId());
        assertNull(el.getName());
        assertNull(el.getDescription());

        // setters and getters
        el.setId(100L);
        el.setName("Name100");
        el.setDescription("Desc100");

        assertEquals(Long.valueOf(100L), el.getId());
        assertEquals("Name100", el.getName());
        assertEquals("Desc100", el.getDescription());
    }

    @Test
    void allArgsConstructor_setsFields() {
        ConcreteCatalogElement el = new ConcreteCatalogElement(1L, "n", "d");
        assertEquals(Long.valueOf(1L), el.getId());
        assertEquals("n", el.getName());
        assertEquals("d", el.getDescription());
    }

    @Test
    void equals_hashCode_and_type_checks() {
        ConcreteCatalogElement a = new ConcreteCatalogElement(2L, "A", "AA");
        ConcreteCatalogElement b = new ConcreteCatalogElement(2L, "A", "AA");
        ConcreteCatalogElement c = new ConcreteCatalogElement(3L, "B", "BB");

        // reflexive & symmetric for equal objects
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // different values -> not equal
        assertNotEquals(a, c);

        // not equal to null or different type
        assertNotEquals(null, a);
        assertNotEquals("some string", a);
    }

    @Test
    void equals_and_hashCode_handle_null_fields_consistently() {
        ConcreteCatalogElement x = new ConcreteCatalogElement(null, null, null);
        ConcreteCatalogElement y = new ConcreteCatalogElement(null, null, null);

        assertEquals(x, y);
        assertEquals(x.hashCode(), y.hashCode());

        assertNull(x.getId());
        assertNull(x.getName());
        assertNull(x.getDescription());
    }

    @Test
    void fields_are_annotated_with_validation_constraints() throws NoSuchFieldException {
        Field idField = CatalogElement.class.getDeclaredField("id");
        Field nameField = CatalogElement.class.getDeclaredField("name");
        Field descField = CatalogElement.class.getDeclaredField("description");

        assertTrue(idField.isAnnotationPresent(NotNull.class), "id should be annotated with @NotNull");
        assertTrue(nameField.isAnnotationPresent(NotBlank.class), "name should be annotated with @NotBlank");
        assertTrue(descField.isAnnotationPresent(NotBlank.class), "description should be annotated with @NotBlank");
    }
}
