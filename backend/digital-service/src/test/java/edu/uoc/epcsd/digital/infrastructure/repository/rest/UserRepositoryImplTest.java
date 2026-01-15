package edu.uoc.epcsd.digital.infrastructure.repository.rest;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserRepositoryImplTest {

    @Mock
    private org.springframework.web.client.RestTemplate restTemplate;

    @InjectMocks
    private UserRepositoryImpl repository;

    @Captor
    private ArgumentCaptor<HttpEntity> httpEntityCaptor;

    private final String userServiceUrlValue = "http://userservice/users/{email}";

    @BeforeEach
    void setUp() throws Exception {
        // set private @Value field userServiceUrl
        Field f = UserRepositoryImpl.class.getDeclaredField("userServiceUrl");
        f.setAccessible(true);
        f.set(repository, userServiceUrlValue);
        // ensure no leftover request attributes
        RequestContextHolder.resetRequestAttributes();
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void returns_true_when_response_is_ok_and_no_request_attributes() {
        // no request attributes (covers attrs == null branch)
        RequestContextHolder.resetRequestAttributes();

        when(restTemplate.exchange(
                eq(userServiceUrlValue),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(GetUserResponse.class),
                eq("a@x")
        )).thenReturn(new ResponseEntity<>(HttpStatus.OK));

        boolean found = repository.findUserByEmail("a@x");
        assertTrue(found);

        verify(restTemplate).exchange(
                eq(userServiceUrlValue),
                eq(HttpMethod.GET),
                httpEntityCaptor.capture(),
                eq(GetUserResponse.class),
                eq("a@x")
        );

        HttpHeaders sentHeaders = httpEntityCaptor.getValue().getHeaders();
        assertNull(sentHeaders.getFirst("Cookie"), "no request attrs -> no Cookie header should be forwarded");
    }

    @Test
    void returns_true_when_request_attributes_present_but_header_null() {
        // attrs non-null but header is null (covers attrs != null and header == null branch)
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getHeader("Cookie")).thenReturn(null);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(req));

        when(restTemplate.exchange(
                eq(userServiceUrlValue),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(GetUserResponse.class),
                eq("b@x")
        )).thenReturn(new ResponseEntity<>(HttpStatus.OK));

        boolean found = repository.findUserByEmail("b@x");
        assertTrue(found);

        verify(restTemplate).exchange(
                eq(userServiceUrlValue),
                eq(HttpMethod.GET),
                httpEntityCaptor.capture(),
                eq(GetUserResponse.class),
                eq("b@x")
        );

        HttpHeaders sentHeaders = httpEntityCaptor.getValue().getHeaders();
        assertNull(sentHeaders.getFirst("Cookie"), "attrs present but header null -> no Cookie forwarded");
    }

    @Test
    void forwards_cookie_header_when_present_and_returns_true() {
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getHeader("Cookie")).thenReturn("SESSION=abc; other=1");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(req));

        when(restTemplate.exchange(
                eq(userServiceUrlValue),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(GetUserResponse.class),
                eq("c@x")
        )).thenReturn(new ResponseEntity<>(HttpStatus.OK));

        boolean found = repository.findUserByEmail("c@x");
        assertTrue(found);

        verify(restTemplate).exchange(
                eq(userServiceUrlValue),
                eq(HttpMethod.GET),
                httpEntityCaptor.capture(),
                eq(GetUserResponse.class),
                eq("c@x")
        );

        HttpHeaders sentHeaders = httpEntityCaptor.getValue().getHeaders();
        assertEquals("SESSION=abc; other=1", sentHeaders.getFirst("Cookie"));
    }

    @Test
    void returns_false_when_response_is_not_found() {
        when(restTemplate.exchange(
                eq(userServiceUrlValue),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(GetUserResponse.class),
                eq("d@x")
        )).thenReturn(new ResponseEntity<>(HttpStatus.NOT_FOUND));

        boolean found = repository.findUserByEmail("d@x");
        assertFalse(found);
    }

    @Test
    void throws_runtime_exception_for_other_statuses() {
        when(restTemplate.exchange(
                eq(userServiceUrlValue),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(GetUserResponse.class),
                eq("e@x")
        )).thenReturn(new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> repository.findUserByEmail("e@x"));
        assertTrue(ex.getMessage().contains("e@x"));
    }
}
