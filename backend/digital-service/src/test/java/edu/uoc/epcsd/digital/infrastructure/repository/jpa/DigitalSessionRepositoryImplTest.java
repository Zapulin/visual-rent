package edu.uoc.epcsd.digital.infrastructure.repository.jpa;

import edu.uoc.epcsd.digital.domain.DigitalSession;
import edu.uoc.epcsd.digital.domain.DigitalStatus;
import edu.uoc.epcsd.digital.domain.exception.UserNotFoundException;
import edu.uoc.epcsd.digital.domain.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DigitalSessionRepositoryImplTest {

    @Mock
    SpringDataDigitalSessionRepository jpaDigitalSessionRepository;

    @Mock
    UserRepository userRepository;

    @InjectMocks
    DigitalSessionRepositoryImpl repository;

    @Captor
    ArgumentCaptor<DigitalSessionEntity> entityCaptor;

    @Test
    void findAll_getById_and_findByUser_map_entities_to_domain_and_handle_empty() {
        DigitalSessionEntity e1 = DigitalSessionEntity.builder()
                .id(1L)
                .email("a@x")
                .description("A")
                .status(DigitalStatus.AVAILABLE)
                .build();

        DigitalSessionEntity e2 = DigitalSessionEntity.builder()
                .id(2L)
                .email("b@x")
                .description("B")
                .status(DigitalStatus.REVIEW_PENDING)
                .build();

        when(jpaDigitalSessionRepository.findAll()).thenReturn(Arrays.asList(e1, e2));
        when(jpaDigitalSessionRepository.getDigitalSessionById(2L)).thenReturn(Optional.of(e2));
        when(jpaDigitalSessionRepository.findDigitalSessionByUser("b@x")).thenReturn(List.of(e2));
        when(jpaDigitalSessionRepository.getDigitalSessionById(999L)).thenReturn(Optional.empty());

        List<DigitalSession> all = repository.findAllDigitalSession();
        assertEquals(2, all.size());
        assertTrue(all.stream().anyMatch(d -> d.getId().equals(1L)));
        assertTrue(all.stream().anyMatch(d -> d.getId().equals(2L)));

        Optional<DigitalSession> byId = repository.getDigitalSessionById(2L);
        assertTrue(byId.isPresent());
        assertEquals("B", byId.get().getDescription());

        Optional<DigitalSession> byIdMissing = repository.getDigitalSessionById(999L);
        assertFalse(byIdMissing.isPresent());

        List<DigitalSession> byUser = repository.findDigitalSessionByUser("b@x");
        assertEquals(1, byUser.size());
        assertEquals("b@x", byUser.get(0).getEmail());

        verify(jpaDigitalSessionRepository).findAll();
        verify(jpaDigitalSessionRepository).getDigitalSessionById(2L);
        verify(jpaDigitalSessionRepository).getDigitalSessionById(999L);
        verify(jpaDigitalSessionRepository).findDigitalSessionByUser("b@x");
    }

    @Test
    void createDigitalSession_saves_when_user_exists_and_throws_when_user_missing() {
        DigitalSession domain = DigitalSession.builder()
                .id(null)
                .email("creator@x")
                .description("create")
                .status(DigitalStatus.AVAILABLE)
                .build();

        DigitalSessionEntity saved = DigitalSessionEntity.fromDomain(domain);
        saved.setId(123L);

        when(userRepository.findUserByEmail("creator@x")).thenReturn(true);
        when(jpaDigitalSessionRepository.save(any())).thenReturn(saved);

        Long createdId = repository.createDigitalSession(domain);
        assertEquals(123L, createdId);

        verify(userRepository).findUserByEmail("creator@x");
        verify(jpaDigitalSessionRepository).save(entityCaptor.capture());
        DigitalSessionEntity passed = entityCaptor.getValue();
        assertEquals("creator@x", passed.getEmail());
        assertEquals("create", passed.getDescription());

        // user missing path
        when(userRepository.findUserByEmail("missing@x")).thenReturn(false);
        DigitalSession bad = DigitalSession.builder().id(null).email("missing@x").description("x").build();
        UserNotFoundException ex = assertThrows(UserNotFoundException.class, () -> repository.createDigitalSession(bad));
        assertTrue(ex.getMessage().contains("missing@x"));
    }

    @Test
    void updateDigitalSession_updates_fields_sets_status_and_throws_for_missing_user_or_entity() {
        DigitalSessionEntity existing = DigitalSessionEntity.builder()
                .id(7L)
                .email("old@x")
                .description("old")
                .status(DigitalStatus.NOT_AVAILABLE)
                .build();

        DigitalSessionEntity saved = DigitalSessionEntity.builder()
                .id(7L)
                .email("new@x")
                .description("new")
                .status(DigitalStatus.AVAILABLE)
                .build();

        DigitalSession updateDomain = DigitalSession.builder()
                .id(7L)
                .email("new@x")
                .description("new")
                .status(DigitalStatus.REVIEW_PENDING) // domain status ignored by impl (sets AVAILABLE)
                .build();

        when(userRepository.findUserByEmail("new@x")).thenReturn(true);
        when(jpaDigitalSessionRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(jpaDigitalSessionRepository.save(any())).thenReturn(saved);

        Long res = repository.updateDigitalSession(updateDomain);
        assertEquals(7L, res);

        verify(userRepository).findUserByEmail("new@x");
        verify(jpaDigitalSessionRepository).findById(7L);
        verify(jpaDigitalSessionRepository).save(entityCaptor.capture());
        DigitalSessionEntity toSave = entityCaptor.getValue();
        assertEquals("new@x", toSave.getEmail());
        assertEquals("new", toSave.getDescription());
        assertSame(DigitalStatus.AVAILABLE, toSave.getStatus());

        // missing user -> UserNotFoundException
        when(userRepository.findUserByEmail("nouser@x")).thenReturn(false);
        DigitalSession domainNoUser = DigitalSession.builder().id(1L).email("nouser@x").description("d").build();
        UserNotFoundException ex = assertThrows(UserNotFoundException.class, () -> repository.updateDigitalSession(domainNoUser));
        assertTrue(ex.getMessage().contains("nouser@x"));

        // missing entity -> IllegalArgumentException
        when(userRepository.findUserByEmail("exists@x")).thenReturn(true);
        when(jpaDigitalSessionRepository.findById(999L)).thenReturn(Optional.empty());
        DigitalSession domainMissing = DigitalSession.builder().id(999L).email("exists@x").description("d").build();
        assertThrows(IllegalArgumentException.class, () -> repository.updateDigitalSession(domainMissing));
    }

    @Test
    void removeDigitalSession_delegates_to_jpa_delete() {
        DigitalSession toRemove = DigitalSession.builder()
                .id(42L)
                .email("del@x")
                .description("del")
                .status(DigitalStatus.AVAILABLE)
                .build();

        doNothing().when(jpaDigitalSessionRepository).delete(any(DigitalSessionEntity.class));

        repository.removeDigitalSession(toRemove);

        verify(jpaDigitalSessionRepository).delete(entityCaptor.capture());
        DigitalSessionEntity deleted = entityCaptor.getValue();
        assertEquals("del@x", deleted.getEmail());
        assertEquals("del", deleted.getDescription());
        assertEquals(42L, deleted.getId());
    }
}
