package edu.uoc.epcsd.user.infrastructure.repository.jpa;

import edu.uoc.epcsd.user.domain.Alert;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlertRepositoryImplTest {

    @Mock
    SpringDataAlertRepository jpaRepository;

    @Mock
    SpringDataUserRepository jpaUserRepository;

    @InjectMocks
    AlertRepositoryImpl repository;

    @Test
    void findAllAlerts_maps_entities_to_domain_list() {
        AlertEntity e = mock(AlertEntity.class);
        Alert domain = Alert.builder().id(1L).productId(2L).userId(3L).from(LocalDate.now()).to(LocalDate.now()).build();
        when(e.toDomain()).thenReturn(domain);
        when(jpaRepository.findAll()).thenReturn(List.of(e));

        List<Alert> result = repository.findAllAlerts();

        assertEquals(1, result.size());
        assertSame(domain, result.get(0));
        verify(jpaRepository).findAll();
    }

    @Test
    void findAlertById_returns_present_and_absent_optionals() {
        Long id = 5L;
        AlertEntity entity = mock(AlertEntity.class);
        Alert domain = Alert.builder().id(id).build();
        when(entity.toDomain()).thenReturn(domain);

        when(jpaRepository.findById(id)).thenReturn(Optional.of(entity));
        Optional<Alert> present = repository.findAlertById(id);
        assertTrue(present.isPresent());
        assertSame(domain, present.get());
        verify(jpaRepository).findById(id);

        when(jpaRepository.findById(id)).thenReturn(Optional.empty());
        Optional<Alert> absent = repository.findAlertById(id);
        assertFalse(absent.isPresent());
        verify(jpaRepository, times(2)).findById(id);
    }

    @Test
    void findAlertsByProductAndDate_delegates_and_maps() {
        Long productId = 10L;
        LocalDate date = LocalDate.of(2025, 1, 1);

        AlertEntity entity = mock(AlertEntity.class);
        Alert domain = Alert.builder().id(2L).productId(productId).from(date).to(date).build();
        when(entity.toDomain()).thenReturn(domain);
        when(jpaRepository.findAllByProductIdAndFromLessThanEqualAndToGreaterThanEqual(productId, date, date))
                .thenReturn(List.of(entity));

        List<Alert> result = repository.findAlertsByProductAndDate(productId, date);

        assertEquals(1, result.size());
        assertSame(domain, result.get(0));
        verify(jpaRepository).findAllByProductIdAndFromLessThanEqualAndToGreaterThanEqual(productId, date, date);
    }

    @Test
    void findAlertsByUserAndInterval_delegates_and_maps() {
        Long userId = 20L;
        LocalDate from = LocalDate.of(2024, 1, 1);
        LocalDate to = LocalDate.of(2024, 12, 31);

        AlertEntity entity = mock(AlertEntity.class);
        Alert domain = Alert.builder().id(3L).userId(userId).from(from).to(to).build();
        when(entity.toDomain()).thenReturn(domain);
        when(jpaRepository.findAlertsByUserAndInterval(userId, from, to)).thenReturn(List.of(entity));

        List<Alert> result = repository.findAlertsByUserAndInterval(userId, from, to);

        assertEquals(1, result.size());
        assertSame(domain, result.get(0));
        verify(jpaRepository).findAlertsByUserAndInterval(userId, from, to);
    }

    @Test
    void createAlert_saves_entity_with_user_and_returns_generated_id() {
        Long userId = 7L;
        Alert domainAlert = Alert.builder()
                .userId(userId)
                .productId(99L)
                .from(LocalDate.of(2025, 6, 1))
                .to(LocalDate.of(2025, 6, 30))
                .build();

        UserEntity userEntity = new UserEntity();
        userEntity.setId(userId);

        when(jpaUserRepository.findById(userId)).thenReturn(Optional.of(userEntity));

        AlertEntity savedReturned = new AlertEntity();
        savedReturned.setId(55L);
        when(jpaRepository.save(any(AlertEntity.class))).thenReturn(savedReturned);

        Long createdId = repository.createAlert(domainAlert);

        assertEquals(55L, createdId);
        ArgumentCaptor<AlertEntity> captor = ArgumentCaptor.forClass(AlertEntity.class);
        verify(jpaRepository).save(captor.capture());
        AlertEntity passedToSave = captor.getValue();
        assertSame(userEntity, passedToSave.getUser());
    }

    @Test
    void createAlert_throws_when_user_missing_and_does_not_call_save() {
        Long userId = 8L;
        Alert domainAlert = Alert.builder().userId(userId).build();

        when(jpaUserRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> repository.createAlert(domainAlert));
        verify(jpaRepository, never()).save(any());
    }
}
