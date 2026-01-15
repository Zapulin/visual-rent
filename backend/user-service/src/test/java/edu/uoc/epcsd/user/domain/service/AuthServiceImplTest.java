package edu.uoc.epcsd.user.domain.service;

import edu.uoc.epcsd.user.domain.User;
import edu.uoc.epcsd.user.domain.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    UserRepository userRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    AuthServiceImpl service;

    @Test
    void login_userNotFound_returnsEmpty() {
        when(userRepository.findUserByEmail("noone@example.com")).thenReturn(Optional.empty());

        Optional<User> result = service.login("noone@example.com", "secret");

        assertFalse(result.isPresent());
        verify(userRepository).findUserByEmail("noone@example.com");
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void login_passwordMatches_returnsUser() {
        User user = mock(User.class);
        when(userRepository.findUserByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(user.getPassword()).thenReturn("encodedPwd");
        when(passwordEncoder.matches("plain", "encodedPwd")).thenReturn(true);

        Optional<User> result = service.login("user@example.com", "plain");

        assertTrue(result.isPresent());
        assertSame(user, result.get());
        verify(userRepository).findUserByEmail("user@example.com");
        verify(passwordEncoder).matches("plain", "encodedPwd");
    }

    @Test
    void login_passwordDoesNotMatch_returnsEmpty() {
        User user = mock(User.class);
        when(userRepository.findUserByEmail("user2@example.com")).thenReturn(Optional.of(user));
        when(user.getPassword()).thenReturn("encodedPwd2");
        when(passwordEncoder.matches("wrong", "encodedPwd2")).thenReturn(false);

        Optional<User> result = service.login("user2@example.com", "wrong");

        assertFalse(result.isPresent());
        verify(userRepository).findUserByEmail("user2@example.com");
        verify(passwordEncoder).matches("wrong", "encodedPwd2");
    }
}
