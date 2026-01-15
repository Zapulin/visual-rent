package edu.uoc.epcsd.user.infrastructure.security;

import edu.uoc.epcsd.user.domain.User;
import edu.uoc.epcsd.user.domain.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;

import javax.servlet.FilterChain;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    JwtService jwtService;

    @Mock
    UserRepository userRepository;

    @Mock
    HttpServletRequest request;

    @Mock
    HttpServletResponse response;

    @Mock
    FilterChain filterChain;

    @AfterEach
    void cleanup() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilter_internal_handles_null_cookies_and_calls_chain() throws Exception {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, userRepository);

        when(request.getCookies()).thenReturn(null);

        filter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtService, userRepository);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void doFilter_internal_handles_cookies_without_target_cookie() throws Exception {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, userRepository);

        when(jwtService.getCookieName()).thenReturn("MY_JWT");
        Cookie[] cookies = new Cookie[] { new Cookie("OTHER", "v") };
        when(request.getCookies()).thenReturn(cookies);

        filter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verify(jwtService).getCookieName();
        verify(jwtService, never()).isTokenValid(anyString());
        verifyNoInteractions(userRepository);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void doFilter_internal_token_present_but_invalid() throws Exception {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, userRepository);

        when(jwtService.getCookieName()).thenReturn("JWT");
        Cookie[] cookies = new Cookie[] { new Cookie("JWT", "bad-token") };
        when(request.getCookies()).thenReturn(cookies);
        when(jwtService.isTokenValid("bad-token")).thenReturn(false);

        filter.doFilterInternal(request, response, filterChain);

        verify(jwtService).getCookieName();
        verify(jwtService).isTokenValid("bad-token");
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(userRepository);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void doFilter_internal_token_valid_but_security_context_already_set() throws Exception {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, userRepository);

        when(jwtService.getCookieName()).thenReturn("JWT");
        Cookie[] cookies = new Cookie[] { new Cookie("JWT", "tok") };
        when(request.getCookies()).thenReturn(cookies);
        when(jwtService.isTokenValid("tok")).thenReturn(true);

        Authentication existing = mock(Authentication.class);
        SecurityContextHolder.getContext().setAuthentication(existing);

        filter.doFilterInternal(request, response, filterChain);

        verify(jwtService).getCookieName();
        verify(jwtService).isTokenValid("tok");
        // Since authentication is already present, extractEmail and user lookup should not be called
        verify(jwtService, never()).extractEmail(anyString());
        verifyNoInteractions(userRepository);
        verify(filterChain).doFilter(request, response);
        assertSame(existing, SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void doFilter_internal_token_valid_but_user_not_found() throws Exception {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, userRepository);

        when(jwtService.getCookieName()).thenReturn("JWT");
        Cookie[] cookies = new Cookie[] { new Cookie("JWT", "tok") };
        when(request.getCookies()).thenReturn(cookies);
        when(jwtService.isTokenValid("tok")).thenReturn(true);
        when(jwtService.extractEmail("tok")).thenReturn("noone@example.com");
        when(userRepository.findUserByEmail("noone@example.com")).thenReturn(Optional.empty());

        filter.doFilterInternal(request, response, filterChain);

        verify(jwtService).getCookieName();
        verify(jwtService).isTokenValid("tok");
        verify(jwtService).extractEmail("tok");
        verify(userRepository).findUserByEmail("noone@example.com");
        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void doFilter_internal_token_valid_and_user_found_sets_authentication() throws Exception {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, userRepository);

        when(jwtService.getCookieName()).thenReturn("JWT");
        Cookie[] cookies = new Cookie[] { new Cookie("JWT", "good-token") };
        when(request.getCookies()).thenReturn(cookies);
        when(jwtService.isTokenValid("good-token")).thenReturn(true);
        when(jwtService.extractEmail("good-token")).thenReturn("user@domain.com");

        User u = User.builder().id(1L).email("user@domain.com").role("ADMIN").build();
        when(userRepository.findUserByEmail("user@domain.com")).thenReturn(Optional.of(u));

        filter.doFilterInternal(request, response, filterChain);

        verify(jwtService).getCookieName();
        verify(jwtService).isTokenValid("good-token");
        verify(jwtService).extractEmail("good-token");
        verify(userRepository).findUserByEmail("user@domain.com");
        verify(filterChain).doFilter(request, response);

        var auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertEquals("user@domain.com", auth.getPrincipal());
        assertNull(auth.getCredentials());
        assertTrue(auth.getAuthorities().stream().anyMatch(a -> a.equals(new SimpleGrantedAuthority("ROLE_ADMIN"))));
        assertNotNull(auth.getDetails());
    }
}
