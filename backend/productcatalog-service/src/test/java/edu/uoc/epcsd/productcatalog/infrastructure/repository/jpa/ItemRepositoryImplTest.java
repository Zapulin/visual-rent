package edu.uoc.epcsd.productcatalog.infrastructure.repository.jpa;

import edu.uoc.epcsd.productcatalog.domain.Item;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.EmptyResultDataAccessException;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemRepositoryImplTest {

    @Mock
    SpringDataItemRepository jpaRepository;

    @Mock
    SpringDataProductRepository jpaProductRepository;

    @InjectMocks
    ItemRepositoryImpl repository;

    @Test
    void findAllItems_returnsEmptyAndNonEmptyLists() {
        // empty case
        when(jpaRepository.findAll()).thenReturn(List.of());
        List<Item> empty = repository.findAllItems();
        assertNotNull(empty);
        assertTrue(empty.isEmpty());
        verify(jpaRepository).findAll();

        // non-empty
        Item domain = Item.builder().serialNumber("s1").productId(10L).build();
        ItemEntity entity = ItemEntity.fromDomain(domain);

        // attach a ProductEntity with the expected id so toDomain() won't NPE
        ProductEntity productEntity = mock(ProductEntity.class);
        when(productEntity.getId()).thenReturn(10L);
        entity.setProduct(productEntity);

        when(jpaRepository.findAll()).thenReturn(List.of(entity));
        List<Item> result = repository.findAllItems();
        assertEquals(1, result.size());
        assertEquals("s1", result.get(0).getSerialNumber());
        assertEquals(Long.valueOf(10L), result.get(0).getProductId());
        verify(jpaRepository, times(2)).findAll();
    }

    @Test
    void findBySerialNumber_present_and_absent() {
        Item domain = Item.builder().serialNumber("s2").productId(2L).build();
        ItemEntity entity = ItemEntity.fromDomain(domain);

        // attach a ProductEntity with id 2 so toDomain() won't NPE when converting
        ProductEntity productEntity = mock(ProductEntity.class);
        when(productEntity.getId()).thenReturn(2L);
        entity.setProduct(productEntity);

        when(jpaRepository.findItemEntityBySerialNumber("s2")).thenReturn(Optional.of(entity));
        Optional<Item> present = repository.findBySerialNumber("s2");
        assertTrue(present.isPresent());
        assertEquals("s2", present.get().getSerialNumber());

        when(jpaRepository.findItemEntityBySerialNumber("missing")).thenReturn(Optional.empty());
        Optional<Item> absent = repository.findBySerialNumber("missing");
        assertTrue(absent.isEmpty());

        verify(jpaRepository, times(2)).findItemEntityBySerialNumber(anyString());
    }

    @Test
    void findByProductId_withProductLookup_and_emptyResult() {
        Long productId = 5L;
        ProductEntity productEntity = mock(ProductEntity.class);
        when(productEntity.getId()).thenReturn(productId);
        when(jpaProductRepository.getById(productId)).thenReturn(productEntity);

        // empty list returned
        when(jpaRepository.findItemEntitiesByProduct(productEntity)).thenReturn(List.of());
        List<Item> empty = repository.findByProductId(productId);
        assertNotNull(empty);
        assertTrue(empty.isEmpty());

        // non-empty list returned
        Item domain = Item.builder().serialNumber("s3").productId(productId).build();
        ItemEntity entity = ItemEntity.fromDomain(domain);
        // attach product as findByProductId expects entities to have product set
        entity.setProduct(productEntity);

        when(jpaRepository.findItemEntitiesByProduct(productEntity)).thenReturn(List.of(entity));
        List<Item> result = repository.findByProductId(productId);
        assertEquals(1, result.size());
        assertEquals("s3", result.get(0).getSerialNumber());
        assertEquals(productId, result.get(0).getProductId());

        verify(jpaProductRepository, times(2)).getById(productId);
        verify(jpaRepository, times(2)).findItemEntitiesByProduct(productEntity);
    }

    @Test
    void createItem_success_and_throws_when_product_missing() {
        Long productId = 7L;
        Item toCreate = Item.builder().serialNumber(null).productId(productId).build();

        // success path
        ProductEntity productEntity = mock(ProductEntity.class);
        when(jpaProductRepository.findById(productId)).thenReturn(Optional.of(productEntity));

        ItemEntity savedEntity = ItemEntity.fromDomain(toCreate);
        savedEntity.setSerialNumber("created-serial");
        // ensure savedEntity has product to avoid NPE when converting
        savedEntity.setProduct(productEntity);
        when(jpaRepository.save(any(ItemEntity.class))).thenReturn(savedEntity);

        String serial = repository.createItem(toCreate);
        assertEquals("created-serial", serial);

        ArgumentCaptor<ItemEntity> captor = ArgumentCaptor.forClass(ItemEntity.class);
        verify(jpaRepository).save(captor.capture());
        ItemEntity passed = captor.getValue();
        assertNotNull(passed.getProduct());
        assertSame(productEntity, passed.getProduct());

        // failure path: product missing -> IllegalArgumentException
        when(jpaProductRepository.findById(99L)).thenReturn(Optional.empty());
        Item bad = Item.builder().serialNumber("x").productId(99L).build();
        assertThrows(IllegalArgumentException.class, () -> repository.createItem(bad));
        verify(jpaProductRepository).findById(99L);
    }

    @Test
    void save_delegates_and_returns_savedDomain_and_throws_when_product_missing() {
        Long productId = 9L;
        Item toSave = Item.builder().serialNumber("s4").productId(productId).build();

        // success path
        ProductEntity productEntity = mock(ProductEntity.class);
        when(jpaProductRepository.findById(productId)).thenReturn(Optional.of(productEntity));
        // ensure mocked productEntity reports an id so toDomain() produces the expected productId
        when(productEntity.getId()).thenReturn(productId);

        ItemEntity savedEntity = ItemEntity.fromDomain(toSave);
        savedEntity.setSerialNumber("s4");
        savedEntity.setProduct(productEntity);

        when(jpaRepository.save(any(ItemEntity.class))).thenReturn(savedEntity);

        Item result = repository.save(toSave);
        assertNotNull(result);
        assertEquals("s4", result.getSerialNumber());
        assertEquals(productId, result.getProductId());
        verify(jpaRepository).save(any(ItemEntity.class));
        verify(jpaProductRepository).findById(productId);

        // missing product -> findById(...).get() will throw NoSuchElementException
        when(jpaProductRepository.findById(99L)).thenReturn(Optional.empty());
        Item bad = Item.builder().serialNumber("b").productId(99L).build();
        assertThrows(NoSuchElementException.class, () -> repository.save(bad));
        verify(jpaProductRepository).findById(99L);
    }

    @Test
    void deleteItem_delegatesToJpa_and_handles_no_such_id_gracefully() {
        String serial = "todel";
        doNothing().when(jpaRepository).deleteById(serial);
        repository.deleteItem(serial);
        verify(jpaRepository).deleteById(serial);

        // simulate behaviour when repository throws (delegation still tested)
        doThrow(new EmptyResultDataAccessException(1)).when(jpaRepository).deleteById("missing");
        assertThrows(EmptyResultDataAccessException.class, () -> repository.deleteItem("missing"));
        verify(jpaRepository).deleteById("missing");
    }
}
