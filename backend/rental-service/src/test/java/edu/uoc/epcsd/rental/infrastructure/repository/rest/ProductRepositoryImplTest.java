package edu.uoc.epcsd.rental.infrastructure.repository.rest;

import edu.uoc.epcsd.rental.domain.service.ProductHasNoItemsException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductRepositoryImplTest {

    @Mock
    private RestTemplate restTemplate;

    private ProductRepositoryImpl repository;

    @BeforeEach
    void setUp() throws Exception {
        repository = new ProductRepositoryImpl(restTemplate);
        Field f = ProductRepositoryImpl.class.getDeclaredField("productServiceUrl");
        f.setAccessible(true);
        f.set(repository, "http://productcatalog/products/{productId}/items");
    }

    @Test
    void getOperationalItems_returns_only_operational_serials() {
        GetItemResponse[] items = new GetItemResponse[]{
                GetItemResponse.builder().serialNumber("S1").status("OPERATIONAL").productId(1L).build(),
                GetItemResponse.builder().serialNumber("S2").status("DOWN").productId(1L).build(),
                GetItemResponse.builder().serialNumber("S3").status("operational").productId(1L).build()
        };

        String expectedUrl = "http://productcatalog/products/1/items";
        when(restTemplate.getForObject(expectedUrl, GetItemResponse[].class)).thenReturn(items);

        List<String> result = repository.getOperationalItems(1L);

        assertEquals(2, result.size());
        assertTrue(result.contains("S1"));
        assertTrue(result.contains("S3"));

        verify(restTemplate, times(1)).getForObject(expectedUrl, GetItemResponse[].class);
    }

    @Test
    void getOperationalItems_returns_empty_list_when_no_operational_items() {
        GetItemResponse[] items = new GetItemResponse[]{
                GetItemResponse.builder().serialNumber("A").status("DOWN").productId(2L).build(),
                GetItemResponse.builder().serialNumber("B").status("MAINTENANCE").productId(2L).build()
        };

        String expectedUrl = "http://productcatalog/products/2/items";
        when(restTemplate.getForObject(expectedUrl, GetItemResponse[].class)).thenReturn(items);

        List<String> result = repository.getOperationalItems(2L);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(restTemplate, times(1)).getForObject(expectedUrl, GetItemResponse[].class);
    }

    @Test
    void getOperationalItems_throws_ProductHasNoItemsException_when_rest_returns_null() {
        String expectedUrl = "http://productcatalog/products/10/items";
        when(restTemplate.getForObject(expectedUrl, GetItemResponse[].class)).thenReturn(null);

        assertThrows(ProductHasNoItemsException.class, () -> repository.getOperationalItems(10L));

        verify(restTemplate, times(1)).getForObject(expectedUrl, GetItemResponse[].class);
    }
}
