package edu.uoc.epcsd.productcatalog.domain;

import org.junit.jupiter.api.Test;

import javax.validation.constraints.NotNull;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    @Test
    void noArgsConstructor_setters_and_getters_work() {
        Product p = new Product();
        // use setters
        p.setDailyPrice(12.5);
        p.setBrand("BrandX");
        p.setModel("ModelY");
        p.setCategoryId(7L);

        // getters reflect set values
        assertEquals(Double.valueOf(12.5), p.getDailyPrice());
        assertEquals("BrandX", p.getBrand());
        assertEquals("ModelY", p.getModel());
        assertEquals(Long.valueOf(7L), p.getCategoryId());
    }

    @Test
    void allArgsConstructor_sets_all_fields() {
        Product p = new Product(99.9, "B", "M", 13L);
        assertEquals(Double.valueOf(99.9), p.getDailyPrice());
        assertEquals("B", p.getBrand());
        assertEquals("M", p.getModel());
        assertEquals(Long.valueOf(13L), p.getCategoryId());
    }

    @Test
    void builder_and_toString_work_and_include_fields() {
        Product p = Product.builder()
                .dailyPrice(1.23)
                .brand("Acme")
                .model("X1")
                .categoryId(3L)
                .build();

        assertEquals(Double.valueOf(1.23), p.getDailyPrice());
        assertEquals("Acme", p.getBrand());
        assertEquals("X1", p.getModel());
        assertEquals(Long.valueOf(3L), p.getCategoryId());

        String s = p.toString();
        assertNotNull(s);
        // toString produced by Lombok should include field values or field names
        assertTrue(s.contains("Acme") || s.toLowerCase().contains("brand"));
        assertTrue(s.contains("X1") || s.toLowerCase().contains("model"));
        assertTrue(s.contains("1.23") || s.toLowerCase().contains("dailyprice"));
    }

    @Test
    void equals_and_hashCode_reflexive_symmetric_and_handles_different_values_and_types() {
        Product a = Product.builder()
                .dailyPrice(5.0)
                .brand("A")
                .model("M")
                .categoryId(2L)
                .build();

        Product b = Product.builder()
                .dailyPrice(5.0)
                .brand("A")
                .model("M")
                .categoryId(2L)
                .build();

        Product c = Product.builder()
                .dailyPrice(6.0)
                .brand("A")
                .model("M")
                .categoryId(2L)
                .build();

        // symmetric / different instances with same data
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // different value -> not equal
        assertNotEquals(a, c);

        // not equal to null
        assertNotEquals(null, a);
    }

    @Test
    void equals_and_hashCode_handle_null_fields_consistently() {
        Product x = new Product(null, null, null, null);
        Product y = Product.builder()
                .dailyPrice(null)
                .brand(null)
                .model(null)
                .categoryId(null)
                .build();

        assertEquals(x, y);
        assertEquals(x.hashCode(), y.hashCode());
        assertNull(x.getDailyPrice());
        assertNull(x.getBrand());
        assertNull(x.getModel());
        assertNull(x.getCategoryId());
    }

    @Test
    void fields_are_annotated_with_notnull() throws NoSuchFieldException {
        Field daily = Product.class.getDeclaredField("dailyPrice");
        Field brand = Product.class.getDeclaredField("brand");
        Field model = Product.class.getDeclaredField("model");
        Field category = Product.class.getDeclaredField("categoryId");

        assertTrue(daily.isAnnotationPresent(NotNull.class));
        assertTrue(brand.isAnnotationPresent(NotNull.class));
        assertTrue(model.isAnnotationPresent(NotNull.class));
        assertTrue(category.isAnnotationPresent(NotNull.class));
    }
}
