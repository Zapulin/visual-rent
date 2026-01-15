package edu.uoc.epcsd.rental.infrastructure.repository.jpa;

import edu.uoc.epcsd.rental.domain.Rental;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RentalRepositoryImplTest {

    @Mock
    private SpringDataRentalRepository jpaRepository;

    private RentalRepositoryImpl repository;

    @BeforeEach
    void setUp() {
        repository = new RentalRepositoryImpl(jpaRepository);
    }

    @Test
    void findAllRentals_returns_mapped_domain_list() {
        RentalEntity e1 = RentalEntity.builder().id(1L).itemId("I1").userId(10L).startDate("s1").endDate("e1").build();
        RentalEntity e2 = RentalEntity.builder().id(2L).itemId("I2").userId(20L).startDate("s2").endDate("e2").build();

        when(jpaRepository.findAll()).thenReturn(Arrays.asList(e1, e2));

        List<Rental> results = repository.findAllRentals();

        assertEquals(2, results.size());
        assertEquals(1L, results.get(0).getId());
        assertEquals("I2", results.get(1).getItemId());

        verify(jpaRepository, times(1)).findAll();
    }

    @Test
    void findAllRentals_returns_empty_when_none() {
        when(jpaRepository.findAll()).thenReturn(Collections.emptyList());

        List<Rental> results = repository.findAllRentals();

        assertNotNull(results);
        assertTrue(results.isEmpty());
        verify(jpaRepository, times(1)).findAll();
    }

    @Test
    void findRentalById_returns_mapped_optional_when_present() {
        RentalEntity e = RentalEntity.builder().id(5L).itemId("X").userId(7L).startDate("s").endDate("e").build();
        when(jpaRepository.findById(5L)).thenReturn(Optional.of(e));

        Optional<Rental> opt = repository.findRentalById(5L);

        assertTrue(opt.isPresent());
        assertEquals(5L, opt.get().getId());
        assertEquals("X", opt.get().getItemId());
        verify(jpaRepository, times(1)).findById(5L);
    }

    @Test
    void findRentalById_returns_empty_when_missing() {
        when(jpaRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Rental> opt = repository.findRentalById(99L);

        assertFalse(opt.isPresent());
        verify(jpaRepository, times(1)).findById(99L);
    }

    @Test
    void findRentalsByUser_delegates_and_maps_results() {
        RentalEntity e1 = RentalEntity.builder().id(11L).itemId("A").userId(42L).startDate("s").endDate("e").build();
        when(jpaRepository.findRentalEntitiesByUserId(42L)).thenReturn(Arrays.asList(e1));

        List<Rental> results = repository.findRentalsByUser(42L);

        assertEquals(1, results.size());
        assertEquals(42L, results.get(0).getUserId());
        verify(jpaRepository, times(1)).findRentalEntitiesByUserId(42L);
    }

    @Test
    void findRentalsByItem_delegates_and_maps_results() {
        RentalEntity e1 = RentalEntity.builder().id(21L).itemId("ITEM-21").userId(2L).startDate("s").endDate("e").build();
        when(jpaRepository.findRentalEntitiesByItemId("ITEM-21")).thenReturn(Arrays.asList(e1));

        List<Rental> results = repository.findRentalsByItem("ITEM-21");

        assertEquals(1, results.size());
        assertEquals("ITEM-21", results.get(0).getItemId());
        verify(jpaRepository, times(1)).findRentalEntitiesByItemId("ITEM-21");
    }

    @Test
    void createRental_converts_saves_and_returns_generated_id() {
        // domain object to create
        Rental domain = Rental.builder()
                .id(null)
                .itemId("NEW")
                .userId(77L)
                .startDate("2026-01-01")
                .endDate("2026-01-02")
                .build();

        // repository will return an entity with generated id
        RentalEntity saved = RentalEntity.builder()
                .id(123L)
                .itemId("NEW")
                .userId(77L)
                .startDate("2026-01-01")
                .endDate("2026-01-02")
                .build();

        when(jpaRepository.save(any(RentalEntity.class))).thenReturn(saved);

        Long resultId = repository.createRental(domain);

        assertEquals(123L, resultId);

        ArgumentCaptor<RentalEntity> captor = ArgumentCaptor.forClass(RentalEntity.class);
        verify(jpaRepository, times(1)).save(captor.capture());

        RentalEntity passed = captor.getValue();
        assertEquals("NEW", passed.getItemId());
        assertEquals(77L, passed.getUserId());
    }

    @Test
    void deleteRental_delegates_to_jpaRepository() {
        doNothing().when(jpaRepository).deleteById(55L);

        repository.deleteRental(55L);

        verify(jpaRepository, times(1)).deleteById(55L);
    }
}
