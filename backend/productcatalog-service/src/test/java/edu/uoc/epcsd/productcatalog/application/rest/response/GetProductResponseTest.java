package edu.uoc.epcsd.productcatalog.application.rest.response;

import edu.uoc.epcsd.productcatalog.domain.Product;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

class GetProductResponseTest {

    @Test
    void fromDomain_convertsAllFields() {
        Product product = Mockito.mock(Product.class);
        Mockito.when(product.getId()).thenReturn(42L);
        Mockito.when(product.getName()).thenReturn("Prod");
        Mockito.when(product.getDescription()).thenReturn("Desc");
        Mockito.when(product.getDailyPrice()).thenReturn(12.5);
        Mockito.when(product.getBrand()).thenReturn("BrandX");
        Mockito.when(product.getModel()).thenReturn("M1");
        Mockito.when(product.getCategoryId()).thenReturn(99L);

        GetProductResponse resp = GetProductResponse.fromDomain(product);

        assertNotNull(resp);
        assertEquals(Long.valueOf(42L), resp.getId());
        assertEquals("Prod", resp.getName());
        assertEquals("Desc", resp.getDescription());
        assertEquals(Double.valueOf(12.5), resp.getDailyPrice());
        assertEquals("BrandX", resp.getBrand());
        assertEquals("M1", resp.getModel());
        assertEquals(Long.valueOf(99L), resp.getCategoryId());
    }

    @Test
    void builder_getters_equals_hashCode_and_toString() {
        GetProductResponse a = GetProductResponse.builder()
                .id(1L)
                .name("N")
                .description("D")
                .dailyPrice(3.14)
                .brand("B")
                .model("Mod")
                .categoryId(7L)
                .build();

        GetProductResponse b = GetProductResponse.builder()
                .id(1L)
                .name("N")
                .description("D")
                .dailyPrice(3.14)
                .brand("B")
                .model("Mod")
                .categoryId(7L)
                .build();

        GetProductResponse c = GetProductResponse.builder()
                .id(2L) // different id to ensure inequality
                .name("N")
                .description("D")
                .dailyPrice(3.14)
                .brand("B")
                .model("Mod")
                .categoryId(7L)
                .build();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);

        String ts = a.toString();
        assertNotNull(ts);
        assertTrue(ts.contains("id=1"));
        assertTrue(ts.contains("name=N"));
    }

    @Test
    void fromDomain_null_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> GetProductResponse.fromDomain(null));
    }
}
