package edu.uoc.epcsd.rental.domain.service;

import edu.uoc.epcsd.rental.domain.Rental;
import edu.uoc.epcsd.rental.domain.repository.RentalRepository;
import edu.uoc.epcsd.rental.infrastructure.repository.rest.ProductRepositoryImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RentalServiceImplTest {

    @Mock
    private RentalRepository rentalRepository;

    @Mock
    private ProductRepositoryImpl productRepositoryImpl;

    @InjectMocks
    private RentalServiceImpl rentalService;

    @Test
    void findAllRentals_delegatesToRepository() {
        when(rentalRepository.findAllRentals()).thenReturn(List.of());
        List<Rental> result = rentalService.findAllRentals();
        verify(rentalRepository).findAllRentals();
        assertNotNull(result);
    }

    @Test
    void createRental_delegatesToRepository() {
        Rental r = Rental.builder().id(1L).userId(2L).itemId("I1").startDate("2026-01-01").endDate("2026-01-02").build();
        when(rentalRepository.createRental(r)).thenReturn(42L);

        Long id = rentalService.createRental(r);

        verify(rentalRepository).createRental(r);
        assertEquals(42L, id);
    }

    @Test
    void isProductAvailable_itemHasNoRentals_returnsTrue() {
        // product has one operational item
        when(productRepositoryImpl.getOperationalItems(10L)).thenReturn(List.of("item-1"));
        // item has no rentals
        when(rentalRepository.findRentalsByItem("item-1")).thenReturn(Collections.emptyList());

        boolean available = rentalService.isProductAvailable(10L, "2026-01-10", "2026-01-12");
        assertTrue(available);
        verify(productRepositoryImpl).getOperationalItems(10L);
        verify(rentalRepository).findRentalsByItem("item-1");
    }

    @Test
    void isProductAvailable_rentalIsAfterExistingRental_returnsTrue() {
        when(productRepositoryImpl.getOperationalItems(20L)).thenReturn(List.of("item-A"));

        // existing rental is entirely before the requested range
        Rental existing = Rental.builder().id(1L).userId(5L).itemId("item-A").startDate("2026-01-01").endDate("2026-01-05").build();
        when(rentalRepository.findRentalsByItem("item-A")).thenReturn(List.of(existing));

        boolean available = rentalService.isProductAvailable(20L, "2026-01-10", "2026-01-12");
        assertTrue(available);
    }

    @Test
    void isProductAvailable_rentalIsBeforeExistingRental_returnsTrue() {
        when(productRepositoryImpl.getOperationalItems(25L)).thenReturn(List.of("item-B"));

        // existing rental is entirely after the requested range
        Rental existing = Rental.builder().id(1L).userId(5L).itemId("item-B").startDate("2026-01-15").endDate("2026-01-20").build();
        when(rentalRepository.findRentalsByItem("item-B")).thenReturn(List.of(existing));

        boolean available = rentalService.isProductAvailable(25L, "2026-01-10", "2026-01-12");
        assertTrue(available);
    }

    @Test
    void isProductAvailable_allItemsOverlap_returnsFalse() {
        when(productRepositoryImpl.getOperationalItems(30L)).thenReturn(List.of("i1", "i2"));

        // both items have rentals that overlap the requested period
        Rental r1 = Rental.builder().id(1L).userId(1L).itemId("i1").startDate("2026-01-10").endDate("2026-01-20").build();
        Rental r2 = Rental.builder().id(2L).userId(2L).itemId("i2").startDate("2026-01-01").endDate("2026-01-15").build();

        when(rentalRepository.findRentalsByItem("i1")).thenReturn(List.of(r1));
        when(rentalRepository.findRentalsByItem("i2")).thenReturn(List.of(r2));

        // requested range overlaps both
        boolean available = rentalService.isProductAvailable(30L, "2026-01-12", "2026-01-13");
        assertFalse(available);
    }

    @Test
    void findRentalById_delegatesToRepository() {
        Rental r = Rental.builder().id(5L).userId(2L).itemId("I1").startDate("2026-01-01").endDate("2026-01-02").build();
        when(rentalRepository.findRentalById(5L)).thenReturn(Optional.of(r));

        Optional<Rental> out = rentalService.findRentalById(5L);
        verify(rentalRepository).findRentalById(5L);
        assertTrue(out.isPresent());
        assertEquals(5L, out.get().getId());
    }

    @Test
    void findRentalsByItem_delegatesToRepository() {
        when(rentalRepository.findRentalsByItem("I1")).thenReturn(List.of());
        List<Rental> list = rentalService.findRentalsByItem("I1");
        verify(rentalRepository).findRentalsByItem("I1");
        assertNotNull(list);
    }

    @Test
    void findRentalsByUser_delegatesToRepository() {
        when(rentalRepository.findRentalsByUser(2L)).thenReturn(List.of());
        List<Rental> list = rentalService.findRentalsByUser(2L);
        verify(rentalRepository).findRentalsByUser(2L);
        assertNotNull(list);
    }

    @Test
    void deleteRental_delegatesToRepository() {
        doNothing().when(rentalRepository).deleteRental(99L);
        rentalService.deleteRental(99L);
        verify(rentalRepository).deleteRental(99L);
    }

    @Test
    void isProductAvailable_whenStartAfterEnd_swapsDates() {
        when(productRepositoryImpl.getOperationalItems(123L)).thenReturn(List.of("item-1"));
        when(rentalRepository.findRentalsByItem("item-1")).thenReturn(Collections.emptyList());

        boolean available = rentalService.isProductAvailable(123L, "2026-01-20", "2026-01-10");
        assertTrue(available);

        verify(productRepositoryImpl).getOperationalItems(123L);
        verify(rentalRepository).findRentalsByItem("item-1");
    }

    @Test
    void isProductAvailable_whenStartDate_isTheReturnDateOfAnotherRental_returnsFalse() {
        when(productRepositoryImpl.getOperationalItems(200L)).thenReturn(List.of("item1"));

        Rental existing = Rental.builder().id(1L).userId(1L).itemId("item1").startDate("2026-01-05").endDate("2026-01-10").build();
        when(rentalRepository.findRentalsByItem("item1")).thenReturn(List.of(existing));

        boolean available = rentalService.isProductAvailable(200L, "2026-01-10", "2026-01-12");
        assertFalse(available);
    }

    @Test
    void isProductAvailable_productHasOneItemAvailableAndAnotherBusy_returnsTrue() {
        when(productRepositoryImpl.getOperationalItems(123L)).thenReturn(List.of("busy-1", "free-1"));

        Rental busy = Rental.builder().id(1L).userId(1L).itemId("busy-1").startDate("2026-01-10").endDate("2026-01-20").build();
        when(rentalRepository.findRentalsByItem("busy-1")).thenReturn(List.of(busy));

        when(rentalRepository.findRentalsByItem("free-1")).thenReturn(Collections.emptyList());

        boolean available = rentalService.isProductAvailable(123L, "2026-01-12", "2026-01-13");
        assertTrue(available);
    }

    @Test
    void isProductAvailable_whenMultipleRentalsOverlap_returnsFalse() {
        when(productRepositoryImpl.getOperationalItems(400L)).thenReturn(List.of("multi-1"));

        Rental r1 = Rental.builder().id(1L).userId(1L).itemId("multi-1").startDate("2026-01-10").endDate("2026-01-15").build();
        Rental r2 = Rental.builder().id(2L).userId(2L).itemId("multi-1").startDate("2026-02-01").endDate("2026-02-05").build();

        when(rentalRepository.findRentalsByItem("multi-1")).thenReturn(List.of(r1, r2));

        boolean available = rentalService.isProductAvailable(400L, "2026-01-12", "2026-01-13");
        assertFalse(available);
    }

    @Test
    void isProductAvailable_whenStartEqualsExistingStart_returnsFalse() {
        when(productRepositoryImpl.getOperationalItems(500L)).thenReturn(List.of("itemX"));

        Rental existing = Rental.builder().id(1L).userId(1L).itemId("itemX").startDate("2026-01-10").endDate("2026-01-15").build();
        when(rentalRepository.findRentalsByItem("itemX")).thenReturn(List.of(existing));

        boolean available = rentalService.isProductAvailable(500L, "2026-01-10", "2026-01-12");
        assertFalse(available);
    }

    @Test
    void isProductAvailable_whenEndEqualsExistingEnd_returnsFalse() {
        when(productRepositoryImpl.getOperationalItems(600L)).thenReturn(List.of("itemY"));

        Rental existing = Rental.builder().id(1L).userId(1L).itemId("itemY").startDate("2026-01-05").endDate("2026-01-12").build();
        when(rentalRepository.findRentalsByItem("itemY")).thenReturn(List.of(existing));

        boolean available = rentalService.isProductAvailable(600L, "2026-01-10", "2026-01-12");
        assertFalse(available);
    }
}
