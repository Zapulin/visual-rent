package edu.uoc.epcsd.user.domain.service;

import edu.uoc.epcsd.user.domain.Alert;
import edu.uoc.epcsd.user.domain.User;
import edu.uoc.epcsd.user.domain.repository.AlertRepository;
import edu.uoc.epcsd.user.domain.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    UserRepository userRepository;

    @Mock
    AlertRepository alertRepository;

    @InjectMocks
    UserServiceImpl service;

    @Test
    void findAllUsers_delegates_to_repository() {
        List<User> expected = List.of(mock(User.class));
        when(userRepository.findAllUsers()).thenReturn(expected);

        List<User> actual = service.findAllUsers();

        assertSame(expected, actual);
        verify(userRepository).findAllUsers();
        verifyNoMoreInteractions(alertRepository);
    }

    @Test
    void findUserById_present_and_absent() {
        Long id = 1L;
        User u = mock(User.class);
        when(userRepository.findUserById(id)).thenReturn(Optional.of(u));

        Optional<User> got = service.findUserById(id);
        assertTrue(got.isPresent());
        assertSame(u, got.get());
        verify(userRepository).findUserById(id);

        when(userRepository.findUserById(id)).thenReturn(Optional.empty());
        Optional<User> empty = service.findUserById(id);
        assertFalse(empty.isPresent());
        verify(userRepository, times(2)).findUserById(id);
    }

    @Test
    void findUserByEmail_delegates_to_repository() {
        String email = "someone@example.com";
        User u = mock(User.class);
        when(userRepository.findUserByEmail(email)).thenReturn(Optional.of(u));

        Optional<User> got = service.findUserByEmail(email);
        assertTrue(got.isPresent());
        assertSame(u, got.get());
        verify(userRepository).findUserByEmail(email);
    }

    @Test
    void createUser_assigns_ADMIN_for_uoc_email_and_delegates() {
        User input = mock(User.class);
        when(input.getEmail()).thenReturn("alice@uoc.edu");
        when(input.getFullName()).thenReturn("Alice A");
        when(input.getPassword()).thenReturn("pass");
        when(input.getPhoneNumber()).thenReturn("999");
        when(userRepository.createUser(any())).thenReturn(42L);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        Long createdId = service.createUser(input);

        assertEquals(42L, createdId);
        verify(userRepository).createUser(captor.capture());
        User created = captor.getValue();

        assertEquals("ADMIN", created.getRole());
        assertEquals("Alice A", created.getFullName());
        assertEquals("alice@uoc.edu", created.getEmail());
        assertEquals("pass", created.getPassword());
        assertEquals("999", created.getPhoneNumber());
    }

    @Test
    void createUser_assigns_USER_for_non_uoc_email_and_delegates() {
        User input = mock(User.class);
        when(input.getEmail()).thenReturn("bob@example.com");
        when(input.getFullName()).thenReturn("Bob B");
        when(input.getPassword()).thenReturn("pwd");
        when(input.getPhoneNumber()).thenReturn("111");
        when(userRepository.createUser(any())).thenReturn(77L);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        Long createdId = service.createUser(input);

        assertEquals(77L, createdId);
        verify(userRepository).createUser(captor.capture());
        User created = captor.getValue();

        assertEquals("USER", created.getRole());
        assertEquals("Bob B", created.getFullName());
        assertEquals("bob@example.com", created.getEmail());
        assertEquals("pwd", created.getPassword());
        assertEquals("111", created.getPhoneNumber());
    }

    @Test
    void getUsersToAlert_maps_alerts_to_users_and_returns_set_deduplicated() {
        Long productId = 10L;
        LocalDate date = LocalDate.of(2025, 12, 31);

        Alert a1 = mock(Alert.class);
        Alert a2 = mock(Alert.class);
        when(a1.getUserId()).thenReturn(7L);
        when(a2.getUserId()).thenReturn(7L); // same user id to exercise set deduplication

        when(alertRepository.findAlertsByProductAndDate(productId, date)).thenReturn(List.of(a1, a2));

        User user = mock(User.class);
        when(userRepository.findUserById(7L)).thenReturn(Optional.of(user));

        Set<User> users = service.getUsersToAlert(productId, date);

        assertEquals(1, users.size());
        assertTrue(users.contains(user));
        verify(alertRepository).findAlertsByProductAndDate(productId, date);
        verify(userRepository, times(2)).findUserById(7L); // called once per alert in the stream
    }

    @Test
    void updateUser_updates_fields_and_delegates() {
        Long userId = 5L;
        User user = User.builder()
                .id(userId)
                .fullName("Old Name")
                .email("old@x")
                .phoneNumber("000")
                .build();

        when(userRepository.findUserById(userId)).thenReturn(Optional.of(user));

        service.updateUser(userId, "New Name", "new@x", "111");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).updateUser(captor.capture());
        User passed = captor.getValue();

        // same instance was updated and passed to repository
        assertSame(user, passed);
        assertEquals("New Name", passed.getFullName());
        assertEquals("new@x", passed.getEmail());
        assertEquals("111", passed.getPhoneNumber());

        verify(userRepository).findUserById(userId);
    }

    @Test
    void updateUser_userNotFound_throwsIllegalArgumentException() {
        Long userId = 99L;
        when(userRepository.findUserById(userId)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.updateUser(userId, "Name", "e@x", "000"));

        assertTrue(ex.getMessage().contains("User not found with id: " + userId));
        verify(userRepository).findUserById(userId);
        verify(userRepository, never()).updateUser(any());
    }
}
