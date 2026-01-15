package edu.uoc.epcsd.user.domain.service;

import edu.uoc.epcsd.user.domain.Alert;
import edu.uoc.epcsd.user.domain.exception.ProductNotFoundException;
import edu.uoc.epcsd.user.domain.repository.AlertRepository;
import edu.uoc.epcsd.user.domain.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlertServiceImplTest {

    @Mock
    AlertRepository alertRepository;

    @Mock
    ProductRepository productRepository;

    @InjectMocks
    AlertServiceImpl service;

    @Test
    void findAllAlerts_delegates_to_repository_and_returns_list() {
        Alert a = mock(Alert.class);
        List<Alert> expected = List.of(a);
        when(alertRepository.findAllAlerts()).thenReturn(expected);

        List<Alert> actual = service.findAllAlerts();

        assertSame(expected, actual);
        verify(alertRepository).findAllAlerts();
        verifyNoMoreInteractions(alertRepository, productRepository);
    }

    @Test
    void findAlertById_returns_present_optional_and_absent_optional() {
        Long id = 1L;
        Alert a = mock(Alert.class);
        when(alertRepository.findAlertById(id)).thenReturn(Optional.of(a));

        Optional<Alert> got = service.findAlertById(id);
        assertTrue(got.isPresent());
        assertSame(a, got.get());
        verify(alertRepository).findAlertById(id);

        // absent case
        when(alertRepository.findAlertById(id)).thenReturn(Optional.empty());
        Optional<Alert> empty = service.findAlertById(id);
        assertFalse(empty.isPresent());
        verify(alertRepository, times(2)).findAlertById(id);
    }

    @Test
    void findAlertsByProductAndDate_delegates_with_given_parameters() {
        Long productId = 10L;
        LocalDate date = LocalDate.of(2025, 1, 1);
        Alert a = mock(Alert.class);
        List<Alert> expected = List.of(a);
        when(alertRepository.findAlertsByProductAndDate(productId, date)).thenReturn(expected);

        List<Alert> actual = service.findAlertsByProductAndDate(productId, date);

        assertSame(expected, actual);
        verify(alertRepository).findAlertsByProductAndDate(productId, date);
    }

    @Test
    void findAlertsByUserAndInterval_delegates_with_given_parameters() {
        Long userId = 20L;
        LocalDate from = LocalDate.of(2024, 1, 1);
        LocalDate to = LocalDate.of(2024, 12, 31);
        Alert a = mock(Alert.class);
        List<Alert> expected = List.of(a);
        when(alertRepository.findAlertsByUserAndInterval(userId, from, to)).thenReturn(expected);

        List<Alert> actual = service.findAlertsByUserAndInterval(userId, from, to);

        assertSame(expected, actual);
        verify(alertRepository).findAlertsByUserAndInterval(userId, from, to);
    }

    @Test
    void createAlert_returns_id_when_product_exists() {
        Alert alert = mock(Alert.class);
        when(alert.getProductId()).thenReturn(33L);
        when(productRepository.existsById(33L)).thenReturn(true);
        when(alertRepository.createAlert(alert)).thenReturn(77L);

        Long createdId = service.createAlert(alert);

        assertEquals(77L, createdId);
        verify(productRepository).existsById(33L);
        verify(alertRepository).createAlert(alert);
    }

    @Test
    void createAlert_throws_ProductNotFoundException_when_product_missing() {
        Alert alert = mock(Alert.class);
        when(alert.getProductId()).thenReturn(44L);
        when(productRepository.existsById(44L)).thenReturn(false);

        ProductNotFoundException ex = assertThrows(ProductNotFoundException.class, () -> service.createAlert(alert));
        assertEquals("Product with id '44' not found", ex.getMessage());

        verify(productRepository).existsById(44L);
        verifyNoInteractions(alertRepository);
    }
}
