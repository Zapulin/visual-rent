package edu.uoc.epcsd.productcatalog.infrastructure.repository.jpa;

import org.junit.jupiter.api.Test;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class CatalogElementTest {

    /**
     * Concrete subclass to instantiate the abstract CatalogElement
     * and to invoke the protected constructors.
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
        ConcreteCatalogElement el = new ConcreteCatalogElement();
        // default null values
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

        // equal instances
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // different values -> not equal
        assertNotEquals(a, c);

        // not equal to null
        assertNotEquals(null, a);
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
    void toString_contains_some_useful_information() {
        ConcreteCatalogElement a = new ConcreteCatalogElement(10L, "N", "D");
        String ts = a.toString();
        assertNotNull(ts);
        // accept class name or field values / names to be present
        boolean ok = ts.contains(a.getClass().getSimpleName())
                || ts.contains("10")
                || ts.contains("N")
                || ts.toLowerCase().contains("name")
                || ts.toLowerCase().contains("description");
        assertTrue(ok, "toString should include class name, id, name, description or field names");
    }

    @Test
    void fields_have_expected_jpa_annotations() throws NoSuchFieldException {
        Field idField = CatalogElement.class.getDeclaredField("id");
        Field nameField = CatalogElement.class.getDeclaredField("name");
        Field descField = CatalogElement.class.getDeclaredField("description");

        assertTrue(idField.isAnnotationPresent(Id.class), "id should be annotated with @Id");
        assertTrue(idField.isAnnotationPresent(GeneratedValue.class), "id should be annotated with @GeneratedValue");
        GeneratedValue gv = idField.getAnnotation(GeneratedValue.class);
        assertEquals(GenerationType.IDENTITY, gv.strategy(), "GeneratedValue strategy should be IDENTITY");

        assertTrue(nameField.isAnnotationPresent(Column.class), "name should be annotated with @Column");
        Column nameCol = nameField.getAnnotation(Column.class);
        assertFalse(nameCol.nullable(), "name column should be non-nullable");

        assertTrue(descField.isAnnotationPresent(Column.class), "description should be annotated with @Column");
        Column descCol = descField.getAnnotation(Column.class);
        assertFalse(descCol.nullable(), "description column should be non-nullable");
    }
}
