package edu.uoc.epcsd.rental.domain.service;

import edu.uoc.epcsd.rental.domain.Rental;
import edu.uoc.epcsd.rental.domain.repository.RentalRepository;
import edu.uoc.epcsd.rental.infrastructure.repository.rest.ProductRepositoryImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
class RentalServiceIntegrationTest {

    @Autowired
    private RentalServiceImpl rentalService;

    @MockBean
    private RentalRepository rentalRepository;

    @MockBean
    private ProductRepositoryImpl productRepositoryImpl;

    @Test
    void contextLoads_and_findAllRentals_delegates() {
        when(rentalRepository.findAllRentals()).thenReturn(List.of());
        List<Rental> out = rentalService.findAllRentals();
        verify(rentalRepository).findAllRentals();
        assertNotNull(out);
    }

    @Test
    void isProductAvailable_swapsDates_whenStartAfterEnd_returnsTrue() {
        when(productRepositoryImpl.getOperationalItems(100L)).thenReturn(List.of("itm-1"));
        when(rentalRepository.findRentalsByItem("itm-1")).thenReturn(Collections.emptyList());

        boolean available = rentalService.isProductAvailable(100L, "2026-01-20", "2026-01-10");
        assertTrue(available);

        verify(productRepositoryImpl).getOperationalItems(100L);
        verify(rentalRepository).findRentalsByItem("itm-1");
    }

    @Test
    void isProductAvailable_whenEndEqualsStart_returnsFalse() {
        when(productRepositoryImpl.getOperationalItems(200L)).thenReturn(List.of("adj-1"));

        Rental existing = Rental.builder()
                .id(1L).userId(1L).itemId("adj-1")
                .startDate("2026-01-05").endDate("2026-01-10").build();
        when(rentalRepository.findRentalsByItem("adj-1")).thenReturn(List.of(existing));

        boolean available = rentalService.isProductAvailable(200L, "2026-01-10", "2026-01-12");
        assertFalse(available);
    }

    @Test
    void isProductAvailable_whenOneItemIsFree_returnsTrue() {
        when(productRepositoryImpl.getOperationalItems(300L)).thenReturn(List.of("busy-1", "free-1"));

        Rental busy = Rental.builder()
                .id(1L).userId(1L).itemId("busy-1")
                .startDate("2026-01-10").endDate("2026-01-20").build();
        when(rentalRepository.findRentalsByItem("busy-1")).thenReturn(List.of(busy));
        when(rentalRepository.findRentalsByItem("free-1")).thenReturn(Collections.emptyList());

        boolean available = rentalService.isProductAvailable(300L, "2026-01-12", "2026-01-13");
        assertTrue(available);
    }

    @Test
    void isProductAvailable_whenAllItemsOverlap_returnsFalse() {
        when(productRepositoryImpl.getOperationalItems(30L)).thenReturn(List.of("i1", "i2"));

        Rental r1 = Rental.builder().id(1L).userId(1L).itemId("i1").startDate("2026-01-10").endDate("2026-01-20").build();
        Rental r2 = Rental.builder().id(2L).userId(2L).itemId("i2").startDate("2026-01-01").endDate("2026-01-15").build();

        when(rentalRepository.findRentalsByItem("i1")).thenReturn(List.of(r1));
        when(rentalRepository.findRentalsByItem("i2")).thenReturn(List.of(r2));

        boolean available = rentalService.isProductAvailable(30L, "2026-01-12", "2026-01-13");
        assertFalse(available);
    }

    @Test
    void repository_crud_delegation_checks() {
        Rental r = Rental.builder().id(5L).userId(2L).itemId("I1").startDate("2026-01-01").endDate("2026-01-02").build();
        when(rentalRepository.findRentalById(5L)).thenReturn(Optional.of(r));
        when(rentalRepository.createRental(r)).thenReturn(42L);

        Optional<Rental> out = rentalService.findRentalById(5L);
        assertTrue(out.isPresent());
        assertEquals(5L, out.get().getId());
        verify(rentalRepository).findRentalById(5L);

        Long id = rentalService.createRental(r);
        assertEquals(42L, id);
        verify(rentalRepository).createRental(r);

        doNothing().when(rentalRepository).deleteRental(99L);
        rentalService.deleteRental(99L);
        verify(rentalRepository).deleteRental(99L);
    }
}
