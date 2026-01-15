package edu.uoc.epcsd.productcatalog.infrastructure.repository.jpa;

import edu.uoc.epcsd.productcatalog.domain.Category;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CategoryEntityTest {

    @Test
    void fromDomain_null_returnsNull() {
        assertNull(CategoryEntity.fromDomain(null));
    }

    @Test
    void fromDomain_mapsNameAndDescription() {
        Category domain = Category.builder()
                .name("category-name")
                .description("category-desc")
                .build();

        CategoryEntity entity = CategoryEntity.fromDomain(domain);

        assertNotNull(entity);
        assertEquals("category-name", entity.getName());
        assertEquals("category-desc", entity.getDescription());
    }

    @Test
    void toDomain_handlesParentNull_andParentPresent() throws Exception {
        // entity with no parent -> parentId must be null
        CategoryEntity entity = CategoryEntity.builder()
                .name("e1")
                .description("d1")
                .build();
        setId(entity, 11L);

        Category domain = entity.toDomain();
        assertEquals(Long.valueOf(11L), domain.getId());
        assertNull(domain.getParentId());
        assertEquals("e1", domain.getName());
        assertEquals("d1", domain.getDescription());

        // entity with parent -> parentId must match parent's id
        CategoryEntity parent = CategoryEntity.builder()
                .name("parent")
                .description("pdesc")
                .build();
        setId(parent, 99L);

        entity.setParent(parent);
        // also exercise children getter/setter
        entity.setChildren(List.of());
        Category domainWithParent = entity.toDomain();
        assertEquals(Long.valueOf(99L), domainWithParent.getParentId());
    }

    // helper: set inherited 'id' field using reflection (walks superclasses)
    private static void setId(Object target, Long id) throws Exception {
        Field f = findField(target.getClass());
        f.setAccessible(true);
        f.set(target, id);
    }

    private static Field findField(Class<?> cls) {
        Class<?> cur = cls;
        while (cur != null) {
            try {
                return cur.getDeclaredField("id");
            } catch (NoSuchFieldException ignored) {
                cur = cur.getSuperclass();
            }
        }
        throw new AssertionError("Field '" + "id" + "' not found in class hierarchy");
    }
}
