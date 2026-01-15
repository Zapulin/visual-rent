package edu.uoc.epcsd.productcatalog.domain.service;

import edu.uoc.epcsd.productcatalog.domain.Item;
import edu.uoc.epcsd.productcatalog.domain.Product;
import edu.uoc.epcsd.productcatalog.domain.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ItemService itemService;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        sampleProduct = Product.builder()
                .id(1L)
                .name("P")
                .description("d")
                .dailyPrice(1.0)
                .brand("B")
                .model("M")
                .categoryId(1L)
                .build();
    }

    @Test
    void findAllProducts_delegatesToRepository() {
        List<Product> expected = List.of(sampleProduct);
        when(productRepository.findAllProducts()).thenReturn(expected);

        List<Product> result = productService.findAllProducts();

        assertSame(expected, result);
        verify(productRepository, times(1)).findAllProducts();
    }

    @Test
    void findProductById_present_and_absent() {
        when(productRepository.findProductById(1L)).thenReturn(Optional.of(sampleProduct));
        Optional<Product> present = productService.findProductById(1L);
        assertTrue(present.isPresent());
        assertEquals(sampleProduct, present.get());

        when(productRepository.findProductById(99L)).thenReturn(Optional.empty());
        Optional<Product> absent = productService.findProductById(99L);
        assertTrue(absent.isEmpty());

        verify(productRepository).findProductById(1L);
        verify(productRepository).findProductById(99L);
    }

    @Test
    void findProductItems_returns_items_when_product_exists() {
        Item i1 = Item.builder().serialNumber("S1").productId(1L).build();
        Item i2 = Item.builder().serialNumber("S2").productId(1L).build();

        when(productRepository.findProductById(1L)).thenReturn(Optional.of(sampleProduct));
        when(itemService.findByProductId(1L)).thenReturn(Arrays.asList(i1, i2));

        List<Item> items = productService.findProductItems(1L);

        assertEquals(2, items.size());
        assertEquals("S1", items.get(0).getSerialNumber());
        assertEquals("S2", items.get(1).getSerialNumber());

        verify(productRepository).findProductById(1L);
        verify(itemService).findByProductId(1L);
    }

    @Test
    void findProductItems_throws_when_product_not_found() {
        when(productRepository.findProductById(2L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> productService.findProductItems(2L));

        verify(productRepository).findProductById(2L);
        verifyNoInteractions(itemService);
    }

    @Test
    void findProductsByExample_delegates_to_repository() {
        Product example = Product.builder().name("P").build();
        when(productRepository.findProductsByExample(example)).thenReturn(List.of(sampleProduct));

        List<Product> res = productService.findProductsByExample(example);

        assertEquals(1, res.size());
        assertEquals(sampleProduct, res.get(0));
        verify(productRepository).findProductsByExample(example);
    }

    @Test
    void createProduct_and_updateProduct_delegate_and_return_ids() {
        when(productRepository.createProduct(sampleProduct)).thenReturn(5L);
        when(productRepository.updateProduct(sampleProduct)).thenReturn(9L);

        Long createdId = productService.createProduct(sampleProduct);
        Long updatedId = productService.updateProduct(sampleProduct);

        assertEquals(Long.valueOf(5L), createdId);
        assertEquals(Long.valueOf(9L), updatedId);

        verify(productRepository).createProduct(sampleProduct);
        verify(productRepository).updateProduct(sampleProduct);
    }

    @Test
    void deleteProduct_deletes_items_and_product_when_present() {
        Item i1 = Item.builder().serialNumber("S1").productId(1L).build();
        Item i2 = Item.builder().serialNumber("S2").productId(1L).build();

        when(productRepository.findProductById(1L)).thenReturn(Optional.of(sampleProduct));
        when(itemService.findByProductId(1L)).thenReturn(Arrays.asList(i1, i2));

        productService.deleteProduct(1L);

        verify(itemService, times(1)).deleteItem("S1");
        verify(itemService, times(1)).deleteItem("S2");
        verify(productRepository, times(1)).deleteProduct(sampleProduct);
    }

    @Test
    void deleteProduct_deletes_product_when_no_items() {
        when(productRepository.findProductById(1L)).thenReturn(Optional.of(sampleProduct));
        when(itemService.findByProductId(1L)).thenReturn(Collections.emptyList());

        productService.deleteProduct(1L);

        verify(itemService, never()).deleteItem(anyString());
        verify(productRepository).deleteProduct(sampleProduct);
    }

    @Test
    void deleteProduct_throws_when_product_missing() {
        when(productRepository.findProductById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> productService.deleteProduct(99L));

        verify(productRepository).findProductById(99L);
        verify(itemService, never()).findByProductId(anyLong());
        verify(productRepository, never()).deleteProduct(any());
    }
}
