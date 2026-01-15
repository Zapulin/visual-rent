package edu.uoc.epcsd.user.infrastructure.repository.rest;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GetProductResponseTest {

    @Test
    void builder_and_allArgs_produce_equal_objects_and_getters_work() {
        Long id = 123L;
        String name = "Prod";
        String description = "Desc";
        Double dailyPrice = 9.99;
        String brand = "BrandX";
        String model = "M1";
        String category = "CategoryA";

        // build via Lombok builder
        GetProductResponse fromBuilder = GetProductResponse.builder()
                .id(id)
                .name(name)
                .description(description)
                .dailyPrice(dailyPrice)
                .brand(brand)
                .model(model)
                .categoryName(category)
                .build();

        // construct via all-args constructor
        GetProductResponse fromAllArgs = new GetProductResponse(
                id, name, description, dailyPrice, brand, model, category
        );

        // getters
        assertEquals(id, fromBuilder.getId());
        assertEquals(name, fromBuilder.getName());
        assertEquals(description, fromBuilder.getDescription());
        assertEquals(dailyPrice, fromBuilder.getDailyPrice());
        assertEquals(brand, fromBuilder.getBrand());
        assertEquals(model, fromBuilder.getModel());
        assertEquals(category, fromBuilder.getCategoryName());

        // equality and hashCode between builder and all-args
        assertEquals(fromBuilder, fromAllArgs);
        assertEquals(fromBuilder.hashCode(), fromAllArgs.hashCode());
    }

    @Test
    void noArgs_constructor_produces_defaults_and_inequality() {
        // no-args constructor (force = true) yields instance with default (null) values
        GetProductResponse empty = new GetProductResponse();

        assertNull(empty.getId());
        assertNull(empty.getName());
        assertNull(empty.getDescription());
        assertNull(empty.getDailyPrice());
        assertNull(empty.getBrand());
        assertNull(empty.getModel());
        assertNull(empty.getCategoryName());

        // compare with a populated instance to exercise equals' not-equal branches
        GetProductResponse populated = GetProductResponse.builder()
                .id(1L)
                .name("x")
                .description("d")
                .dailyPrice(1.0)
                .brand("b")
                .model("m")
                .categoryName("c")
                .build();

        assertNotEquals(empty, populated);
        assertNotNull(empty);
    }

    @Test
    void equals_reflexive_symmetric_and_toString_contains_content() {
        GetProductResponse a = GetProductResponse.builder()
                .id(5L)
                .name("Name")
                .description("Desc")
                .dailyPrice(2.5)
                .brand("Brand")
                .model("Model")
                .categoryName("Cat")
                .build();

        // symmetric
        GetProductResponse b = GetProductResponse.builder()
                .id(5L)
                .name("Name")
                .description("Desc")
                .dailyPrice(2.5)
                .brand("Brand")
                .model("Model")
                .categoryName("Cat")
                .build();

        assertEquals(a, b);

        // different id -> not equal
        GetProductResponse diff = GetProductResponse.builder()
                .id(6L)
                .name("Name")
                .description("Desc")
                .dailyPrice(2.5)
                .brand("Brand")
                .model("Model")
                .categoryName("Cat")
                .build();

        assertNotEquals(a, diff);

        // toString contains key pieces of information
        String ts = a.toString();
        assertTrue(ts.contains("id=5"));
        assertTrue(ts.contains("name=Name"));
        assertTrue(ts.contains("dailyPrice=2.5"));
    }
}
