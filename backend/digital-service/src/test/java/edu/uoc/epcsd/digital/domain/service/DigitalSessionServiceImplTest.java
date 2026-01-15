package edu.uoc.epcsd.digital.domain.service;

import edu.uoc.epcsd.digital.domain.DigitalSession;
import edu.uoc.epcsd.digital.domain.DigitalStatus;
import edu.uoc.epcsd.digital.domain.exception.UserNotFoundException;
import edu.uoc.epcsd.digital.domain.repository.DigitalSessionRepository;
import edu.uoc.epcsd.digital.domain.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DigitalSessionServiceImplTest {

    @Mock
    DigitalSessionRepository digitalSessionRepository;

    @Mock
    UserRepository userRepository;

    @InjectMocks
    DigitalSessionServiceImpl service;

    @Captor
    ArgumentCaptor<DigitalSession> sessionCaptor;

    @Test
    void findAll_and_findByUser_delegate_and_throw_when_user_missing() {
        List<DigitalSession> all = List.of(
                DigitalSession.builder().id(1L).email("a@example.com").description("d").status(DigitalStatus.AVAILABLE).build()
        );
        List<DigitalSession> byUser = List.of(
                DigitalSession.builder().id(2L).email("b@example.com").description("x").status(DigitalStatus.AVAILABLE).build()
        );

        when(digitalSessionRepository.findAllDigitalSession()).thenReturn(all);
        when(userRepository.findUserByEmail("b@example.com")).thenReturn(true);
        when(digitalSessionRepository.findDigitalSessionByUser("b@example.com")).thenReturn(byUser);

        assertSame(all, service.findAllDigitalSession());
        assertSame(byUser, service.findDigitalSessionByUser("b@example.com"));

        verify(digitalSessionRepository).findAllDigitalSession();
        verify(userRepository).findUserByEmail("b@example.com");
        verify(digitalSessionRepository).findDigitalSessionByUser("b@example.com");

        when(userRepository.findUserByEmail("missing@example.com")).thenReturn(false);
        UserNotFoundException ex = assertThrows(UserNotFoundException.class,
                () -> service.findDigitalSessionByUser("missing@example.com"));
        assertTrue(ex.getMessage().contains("missing@example.com"));
    }

    @Test
    void getDigitalSessionById_and_createDigitalSession_delegate_to_repository() {
        DigitalSession s = DigitalSession.builder().id(5L).email("e@x").description("z").status(DigitalStatus.AVAILABLE).build();
        when(digitalSessionRepository.getDigitalSessionById(5L)).thenReturn(Optional.of(s));
        when(digitalSessionRepository.createDigitalSession(s)).thenReturn(77L);

        Optional<DigitalSession> res = service.getDigitalSessionById(5L);
        assertTrue(res.isPresent());
        assertEquals(s, res.get());

        Long created = service.createDigitalSession(s);
        assertEquals(77L, created);

        verify(digitalSessionRepository).getDigitalSessionById(5L);
        verify(digitalSessionRepository).createDigitalSession(s);
    }

    @Test
    void updateDigitalSession_updates_fields_sets_status_and_throws_when_missing() {
        DigitalSession existing = DigitalSession.builder()
                .id(7L)
                .email("old@e")
                .description("old")
                .status(DigitalStatus.AVAILABLE)
                .build();

        when(digitalSessionRepository.getDigitalSessionById(7L)).thenReturn(Optional.of(existing));
        when(digitalSessionRepository.updateDigitalSession(any())).thenReturn(55L);

        Long result = service.updateDigitalSession(7L, "new@e", "newdesc");
        assertEquals(55L, result);

        verify(digitalSessionRepository).getDigitalSessionById(7L);
        verify(digitalSessionRepository).updateDigitalSession(sessionCaptor.capture());
        DigitalSession updated = sessionCaptor.getValue();

        assertEquals("new@e", updated.getEmail());
        assertEquals("newdesc", updated.getDescription());
        // service sets status to NOT_AVAILABLE (enum used in service)
        assertEquals(DigitalStatus.NOT_AVAILABLE, updated.getStatus());

        when(digitalSessionRepository.getDigitalSessionById(999L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.updateDigitalSession(999L, "a", "b"));
    }

    @Test
    void removeDigitalSession_removes_when_found_and_throws_when_missing() {
        DigitalSession existing = DigitalSession.builder().id(8L).email("r@r").description("r").status(DigitalStatus.AVAILABLE).build();
        when(digitalSessionRepository.getDigitalSessionById(8L)).thenReturn(Optional.of(existing));
        doNothing().when(digitalSessionRepository).removeDigitalSession(existing);

        service.removeDigitalSession(8L);

        verify(digitalSessionRepository).getDigitalSessionById(8L);
        verify(digitalSessionRepository).removeDigitalSession(existing);

        when(digitalSessionRepository.getDigitalSessionById(600L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.removeDigitalSession(600L));
    }
}
