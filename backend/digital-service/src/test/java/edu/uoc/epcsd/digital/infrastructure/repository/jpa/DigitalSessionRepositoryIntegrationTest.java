package edu.uoc.epcsd.digital.infrastructure.repository.jpa;

import edu.uoc.epcsd.digital.domain.DigitalSession;
import edu.uoc.epcsd.digital.domain.exception.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest(properties = "spring.sql.init.mode=never")
@ActiveProfiles("test")
class DigitalSessionRepositoryIntegrationTest {

    @Autowired
    private DigitalSessionRepositoryImpl repository;

    @MockBean
    private SpringDataDigitalSessionRepository jpaDigitalSessionRepository;

    @MockBean
    private edu.uoc.epcsd.digital.domain.repository.UserRepository userRepository;

    private DigitalSession sampleDomain(Long id, String email, String description) {
        return DigitalSession.builder()
                .id(id)
                .email(email)
                .description(description)
                .build();
    }

    @Test
    void findAllDigitalSession_returnsMappedList() {
        DigitalSession domain = sampleDomain(3L, "u@x", "d");
        DigitalSessionEntity entity = DigitalSessionEntity.fromDomain(domain);

        when(jpaDigitalSessionRepository.findAll()).thenReturn(List.of(entity));

        List<DigitalSession> result = repository.findAllDigitalSession();

        assertEquals(1, result.size());
        assertEquals(domain.getEmail(), result.get(0).getEmail());
        verify(jpaDigitalSessionRepository).findAll();
    }

    @Test
    void getDigitalSessionById_found_and_not_found() {
        DigitalSession domain = sampleDomain(1L, "a@b", "desc");
        DigitalSessionEntity entity = DigitalSessionEntity.fromDomain(domain);

        when(jpaDigitalSessionRepository.getDigitalSessionById(1L)).thenReturn(Optional.of(entity));
        when(jpaDigitalSessionRepository.getDigitalSessionById(2L)).thenReturn(Optional.empty());

        Optional<DigitalSession> found = repository.getDigitalSessionById(1L);
        Optional<DigitalSession> notFound = repository.getDigitalSessionById(2L);

        assertTrue(found.isPresent());
        assertEquals("a@b", found.get().getEmail());
        assertTrue(notFound.isEmpty());

        verify(jpaDigitalSessionRepository).getDigitalSessionById(1L);
        verify(jpaDigitalSessionRepository).getDigitalSessionById(2L);
    }

    @Test
    void findDigitalSessionByUser_returnsList() {
        DigitalSession domain = sampleDomain(5L, "user@site", "x");
        DigitalSessionEntity entity = DigitalSessionEntity.fromDomain(domain);

        when(jpaDigitalSessionRepository.findDigitalSessionByUser("user@site")).thenReturn(Collections.singletonList(entity));

        List<DigitalSession> result = repository.findDigitalSessionByUser("user@site");

        assertEquals(1, result.size());
        assertEquals("user@site", result.get(0).getEmail());
        verify(jpaDigitalSessionRepository).findDigitalSessionByUser("user@site");
    }

    @Test
    void createDigitalSession_userExists_and_userMissing() {
        DigitalSession toCreate = sampleDomain(null, "exists@u", "desc");
        DigitalSessionEntity saved = DigitalSessionEntity.fromDomain(DigitalSession.builder().id(10L).email("exists@u").description("desc").build());

        // user exists -> success
        when(userRepository.findUserByEmail("exists@u")).thenReturn(true);
        when(jpaDigitalSessionRepository.save(any(DigitalSessionEntity.class))).thenReturn(saved);

        Long id = repository.createDigitalSession(toCreate);
        assertEquals(10L, id);
        verify(userRepository).findUserByEmail("exists@u");
        verify(jpaDigitalSessionRepository).save(any(DigitalSessionEntity.class));

        // user missing -> exception
        when(userRepository.findUserByEmail("missing@u")).thenReturn(false);
        DigitalSession missing = sampleDomain(null, "missing@u", "desc");
        assertThrows(UserNotFoundException.class, () -> repository.createDigitalSession(missing));
        verify(userRepository).findUserByEmail("missing@u");
    }

    @Test
    void updateDigitalSession_success_userMissing_and_entityMissing() {
        DigitalSession existingDomain = sampleDomain(20L, "u@x", "old");
        DigitalSessionEntity existingEntity = DigitalSessionEntity.fromDomain(existingDomain);

        // success: user exists and entity found
        when(userRepository.findUserByEmail("u@x")).thenReturn(true);
        when(jpaDigitalSessionRepository.findById(20L)).thenReturn(Optional.of(existingEntity));
        when(jpaDigitalSessionRepository.save(existingEntity)).thenReturn(existingEntity);

        Long updatedId = repository.updateDigitalSession(existingDomain);
        assertEquals(20L, updatedId);
        verify(userRepository).findUserByEmail("u@x");
        verify(jpaDigitalSessionRepository).findById(20L);
        verify(jpaDigitalSessionRepository).save(existingEntity);

        // user missing -> UserNotFoundException
        DigitalSession domainNoUser = sampleDomain(21L, "nouser@x", "d");
        when(userRepository.findUserByEmail("nouser@x")).thenReturn(false);
        assertThrows(UserNotFoundException.class, () -> repository.updateDigitalSession(domainNoUser));
        verify(userRepository).findUserByEmail("nouser@x");

        // entity missing -> IllegalArgumentException
        DigitalSession domainMissingEntity = sampleDomain(22L, "u@x", "d");
        when(userRepository.findUserByEmail("u@x")).thenReturn(true);
        when(jpaDigitalSessionRepository.findById(22L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> repository.updateDigitalSession(domainMissingEntity));
        verify(jpaDigitalSessionRepository).findById(22L);
    }

    @Test
    void removeDigitalSession_delegatesToJpa_deleteCalled() {
        DigitalSession toRemove = sampleDomain(30L, "r@x", "d");

        doNothing().when(jpaDigitalSessionRepository).delete(any(DigitalSessionEntity.class));

        repository.removeDigitalSession(toRemove);

        verify(jpaDigitalSessionRepository).delete(any(DigitalSessionEntity.class));
    }
}
