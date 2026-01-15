package edu.uoc.epcsd.productcatalog.infrastructure.repository.jpa;

import edu.uoc.epcsd.productcatalog.domain.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Example;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductRepositoryImplTest {

    @Mock
    private SpringDataProductRepository jpaRepository;

    @Mock
    private SpringDataCategoryRepository jpaCategoryRepository;

    @InjectMocks
    private ProductRepositoryImpl sut;

    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        sampleProduct = Product.builder()
                .id(1L)
                .name("PName")
                .description("PDesc")
                .dailyPrice(9.5)
                .brand("BrandX")
                .model("M1")
                .categoryId(7L)
                .build();
    }

    @Test
    void findAllProducts_maps_entities_to_domain() throws Exception {
        // prepare entity with category
        ProductEntity entity = ProductEntity.fromDomain(sampleProduct);
        CategoryEntity cat = CategoryEntity.builder().name("C").description("d").build();
        setId(cat, 7L);
        entity.setCategory(cat);
        setId(entity, 123L);

        when(jpaRepository.findAll()).thenReturn(List.of(entity));

        List<Product> res = sut.findAllProducts();

        assertEquals(1, res.size());
        Product p = res.get(0);
        assertEquals(Long.valueOf(123L), p.getId());
        assertEquals("PName", p.getName());
        assertEquals(Long.valueOf(7L), p.getCategoryId());
        verify(jpaRepository).findAll();
    }

    @Test
    void findProductById_present_and_absent() throws Exception {
        ProductEntity entity = ProductEntity.fromDomain(sampleProduct);
        CategoryEntity cat = CategoryEntity.builder().name("C").description("d").build();
        setId(cat, 7L);
        entity.setCategory(cat);
        setId(entity, 11L);

        when(jpaRepository.findById(11L)).thenReturn(Optional.of(entity));
        Optional<Product> present = sut.findProductById(11L);
        assertTrue(present.isPresent());
        assertEquals(Long.valueOf(11L), present.get().getId());

        when(jpaRepository.findById(99L)).thenReturn(Optional.empty());
        Optional<Product> absent = sut.findProductById(99L);
        assertTrue(absent.isEmpty());

        verify(jpaRepository).findById(11L);
        verify(jpaRepository).findById(99L);
    }

    @Test
    void findProductsByExample_with_category_resolves_category_and_returns_results() throws Exception {
        Product input = Product.builder().name("Prod").categoryId(10L).build();

        // category exists
        CategoryEntity cat = CategoryEntity.builder().name("Cat").description("d").build();
        setId(cat, 10L);
        when(jpaCategoryRepository.findById(10L)).thenReturn(Optional.of(cat));

        // repository returns matching entity
        ProductEntity found = ProductEntity.fromDomain(Product.builder()
                .name("ProductFound")
                .description("Desc")
                .dailyPrice(5.0)
                .brand("B")
                .model("M")
                .categoryId(10L)
                .build());
        found.setCategory(cat);
        setId(found, 55L);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Example<ProductEntity>> exampleCaptor = ArgumentCaptor.forClass((Class) Example.class);
        when(jpaRepository.findAll(exampleCaptor.capture())).thenReturn(List.of(found));

        List<Product> res = sut.findProductsByExample(input);

        assertEquals(1, res.size());
        assertEquals("ProductFound", res.get(0).getName());

        // verify that the example probe contains the category set by the repository lookup
        Example<ProductEntity> captured = exampleCaptor.getValue();
        assertNotNull(captured);
        ProductEntity probe = captured.getProbe();
        assertNotNull(probe.getCategory());
        assertEquals(Long.valueOf(10L), probe.getCategory().getId());

        verify(jpaCategoryRepository).findById(10L);
        verify(jpaRepository).findAll(any(Example.class));
    }

    @Test
    void findProductsByExample_when_category_missing_throws() {
        Product input = Product.builder().name("Prod").categoryId(10L).build();
        when(jpaCategoryRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> sut.findProductsByExample(input));
        verify(jpaCategoryRepository).findById(10L);
        verifyNoInteractions(jpaRepository);
    }

    @Test
    void createProduct_uses_getById_and_saves_entity() throws Exception {
        Product toCreate = Product.builder()
                .name("New")
                .description("desc")
                .dailyPrice(2.0)
                .brand("B")
                .model("M")
                .categoryId(3L)
                .build();

        CategoryEntity cat = CategoryEntity.builder().name("Cat").description("d").build();
        setId(cat, 3L);
        when(jpaCategoryRepository.getById(3L)).thenReturn(cat);

        ProductEntity saved = ProductEntity.fromDomain(toCreate);
        saved.setCategory(cat);
        setId(saved, 999L);
        when(jpaRepository.save(any(ProductEntity.class))).thenReturn(saved);

        Long id = sut.createProduct(toCreate);
        assertEquals(Long.valueOf(999L), id);

        ArgumentCaptor<ProductEntity> captor = ArgumentCaptor.forClass(ProductEntity.class);
        verify(jpaRepository).save(captor.capture());
        assertEquals("New", captor.getValue().getName());

        verify(jpaCategoryRepository).getById(3L);
    }

    @Test
    void updateProduct_updates_fields_and_changes_category_when_present() throws Exception {
        // existing entity in DB
        ProductEntity existing = ProductEntity.fromDomain(Product.builder()
                .name("Old")
                .description("old")
                .dailyPrice(1.0)
                .brand("OldB")
                .model("OldM")
                .categoryId(4L)
                .build());
        setId(existing, 20L);
        CategoryEntity existingCat = CategoryEntity.builder().name("C1").description("d").build();
        setId(existingCat, 4L);
        existing.setCategory(existingCat);

        when(jpaRepository.findById(20L)).thenReturn(Optional.of(existing));

        // new values to update
        Product update = Product.builder()
                .id(20L)
                .name("Updated")
                .description("Updated desc")
                .dailyPrice(3.0)
                .brand("NB")
                .model("NM")
                .categoryId(5L)
                .build();

        CategoryEntity newCat = CategoryEntity.builder().name("C2").description("d2").build();
        setId(newCat, 5L);
        when(jpaCategoryRepository.getById(5L)).thenReturn(newCat);

        when(jpaRepository.save(any(ProductEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        Long id = sut.updateProduct(update);
        assertEquals(Long.valueOf(20L), id);

        ArgumentCaptor<ProductEntity> captor = ArgumentCaptor.forClass(ProductEntity.class);
        verify(jpaRepository).save(captor.capture());
        ProductEntity saved = captor.getValue();
        assertEquals("Updated", saved.getName());
        assertEquals("Updated desc", saved.getDescription());
        assertEquals(Double.valueOf(3.0), saved.getDailyPrice());
        assertNotNull(saved.getCategory());
        assertEquals(Long.valueOf(5L), saved.getCategory().getId());

        verify(jpaRepository).findById(20L);
        verify(jpaCategoryRepository).getById(5L);
    }

    @Test
    void updateProduct_when_missing_throws() {
        Product update = Product.builder().id(999L).name("X").build();
        when(jpaRepository.findById(999L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> sut.updateProduct(update));
        assertTrue(ex.getMessage().contains("does not exist"));
        verify(jpaRepository).findById(999L);
        verify(jpaRepository, never()).save(any());
    }

    @Test
    void deleteProduct_delegates_delete_with_converted_entity() {
        Product toDelete = Product.builder()
                .name("Del")
                .description("D")
                .dailyPrice(1.0)
                .brand("B")
                .model("M")
                .categoryId(2L)
                .build();

        sut.deleteProduct(toDelete);

        ArgumentCaptor<ProductEntity> captor = ArgumentCaptor.forClass(ProductEntity.class);
        verify(jpaRepository).delete(captor.capture());
        ProductEntity deleted = captor.getValue();
        assertEquals("Del", deleted.getName());
        // category may be null because fromDomain uses categoryId to set only when available in domain entity
    }

    // reflection helper to set inherited 'id' field on entities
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
