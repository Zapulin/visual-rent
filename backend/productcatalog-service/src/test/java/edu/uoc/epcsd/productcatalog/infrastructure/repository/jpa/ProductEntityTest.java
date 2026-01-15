package edu.uoc.epcsd.productcatalog.infrastructure.repository.jpa;

import edu.uoc.epcsd.productcatalog.domain.Product;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ProductEntityTest {

    @Test
    void fromDomain_null_returnsNull() {
        assertNull(ProductEntity.fromDomain(null));
    }

    @Test
    void fromDomain_maps_all_fields_and_itemList_default() throws Exception {
        Product product = Mockito.mock(Product.class);
        Mockito.when(product.getId()).thenReturn(123L);
        Mockito.when(product.getName()).thenReturn("PName");
        Mockito.when(product.getDescription()).thenReturn("PDesc");
        Mockito.when(product.getDailyPrice()).thenReturn(9.5);
        Mockito.when(product.getBrand()).thenReturn("BrandZ");
        Mockito.when(product.getModel()).thenReturn("M42");

        ProductEntity entity = ProductEntity.fromDomain(product);
        assertNotNull(entity);

        // read inherited 'id' field via reflection (id is declared in superclass)
        assertEquals(Long.valueOf(123L), readId(entity));
        assertEquals("PName", entity.getName());
        assertEquals("PDesc", entity.getDescription());
        assertEquals(Double.valueOf(9.5), entity.getDailyPrice());
        assertEquals("BrandZ", entity.getBrand());
        assertEquals("M42", entity.getModel());

        // itemList default should be non-null and empty
        List<?> items = entity.getItemList();
        assertNotNull(items);
        assertTrue(items.isEmpty());

        // toString should be non-null and include some field (itemList is excluded)
        String ts = entity.toString();
        assertNotNull(ts);
        assertTrue(ts.contains("dailyPrice=") || ts.contains("brand=") || ts.contains("model="));
    }

    @Test
    void toDomain_with_category_converts_categoryId_and_fields() throws Exception {
        // prepare an entity from domain data
        Product product = Mockito.mock(Product.class);
        Mockito.when(product.getId()).thenReturn(5L);
        Mockito.when(product.getName()).thenReturn("X");
        Mockito.when(product.getDescription()).thenReturn("Y");
        Mockito.when(product.getDailyPrice()).thenReturn(1.23);
        Mockito.when(product.getBrand()).thenReturn("B");
        Mockito.when(product.getModel()).thenReturn("M");

        ProductEntity entity = ProductEntity.fromDomain(product);

        // create category and set its id via reflection
        CategoryEntity category = CategoryEntity.builder().name("cat").description("d").build();
        setId(category, 77L);

        // assign category and ensure toDomain maps category id
        entity.setCategory(category);
        edu.uoc.epcsd.productcatalog.domain.Product domain = entity.toDomain();

        assertEquals(Long.valueOf(5L), domain.getId());
        assertEquals("X", domain.getName());
        assertEquals("Y", domain.getDescription());
        assertEquals(Double.valueOf(1.23), domain.getDailyPrice());
        assertEquals("B", domain.getBrand());
        assertEquals("M", domain.getModel());
        assertEquals(Long.valueOf(77L), domain.getCategoryId());
    }

    @Test
    void toDomain_without_category_throwsNpe() {
        ProductEntity entity = ProductEntity.builder()
                .name("n")
                .description("d")
                .dailyPrice(2.0)
                .brand("b")
                .model("m")
                .build();

        assertThrows(NullPointerException.class, entity::toDomain);
    }

    // reflection helpers to read / set inherited 'id' field (walks superclasses)
    private static Long readId(Object target) throws Exception {
        Field f = findField(target.getClass(), "id");
        f.setAccessible(true);
        return (Long) f.get(target);
    }

    private static void setId(Object target, Long id) throws Exception {
        Field f = findField(target.getClass(), "id");
        f.setAccessible(true);
        f.set(target, id);
    }

    private static Field findField(Class<?> cls, String name) {
        Class<?> cur = cls;
        while (cur != null) {
            try {
                return cur.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                cur = cur.getSuperclass();
            }
        }
        throw new AssertionError("Field '" + name + "' not found in class hierarchy");
    }
}
