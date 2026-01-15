package edu.uoc.epcsd.digital.application.rest;

import edu.uoc.epcsd.digital.application.rest.request.CreateDigitalSessionRequest;
import edu.uoc.epcsd.digital.domain.DigitalSession;
import edu.uoc.epcsd.digital.domain.service.DigitalSessionService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DigitalSessionRESTControllerTest {

    private DigitalSessionService digitalSessionService;
    private DigitalSessionRESTController controller;

    @BeforeEach
    void setUp() {
        digitalSessionService = Mockito.mock(DigitalSessionService.class);
        controller = new DigitalSessionRESTController(digitalSessionService);
        RequestContextHolder.resetRequestAttributes();
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void getAllDigitalSession_returns_list_from_service() {
        DigitalSession a = Mockito.mock(DigitalSession.class);
        DigitalSession b = Mockito.mock(DigitalSession.class);
        when(digitalSessionService.findAllDigitalSession()).thenReturn(Arrays.asList(a, b));

        List<DigitalSession> result = controller.getAllDigitalSession();

        assertEquals(2, result.size());
        assertSame(a, result.get(0));
        assertSame(b, result.get(1));
        verify(digitalSessionService, times(1)).findAllDigitalSession();
    }

    @Test
    void getDigitalSessionById_found_and_not_found() {
        DigitalSession session = Mockito.mock(DigitalSession.class);
        when(digitalSessionService.getDigitalSessionById(1L)).thenReturn(Optional.of(session));
        when(digitalSessionService.getDigitalSessionById(2L)).thenReturn(Optional.empty());

        ResponseEntity<DigitalSession> found = controller.getDigitalSessionById(1L);
        assertEquals(HttpStatus.OK, found.getStatusCode());
        assertSame(session, found.getBody());

        ResponseEntity<DigitalSession> notFound = controller.getDigitalSessionById(2L);
        assertEquals(HttpStatus.NOT_FOUND, notFound.getStatusCode());
        assertNull(notFound.getBody());

        verify(digitalSessionService, times(2)).getDigitalSessionById(anyLong());
    }

    @Test
    void findDigitalSessionByUser_delegates_to_service() {
        DigitalSession session = Mockito.mock(DigitalSession.class);
        when(digitalSessionService.findDigitalSessionByUser("me@example.com")).thenReturn(Collections.singletonList(session));

        List<DigitalSession> result = controller.findDigitalSessionByUser("me@example.com");
        assertEquals(1, result.size());
        assertSame(session, result.get(0));
        verify(digitalSessionService, times(1)).findDigitalSessionByUser("me@example.com");
    }

    @Test
    void createDigitalSession_success_and_serviceThrows() {
        CreateDigitalSessionRequest req = new CreateDigitalSessionRequest("me@example.com", "desc");

        // Populate RequestContextHolder with a MockHttpServletRequest so ServletUriComponentsBuilder can build a real URI
        MockHttpServletRequest mockReq = new MockHttpServletRequest("POST", "/digital/createDigital");
        mockReq.setScheme("http");
        mockReq.setServerName("localhost");
        mockReq.setServerPort(80);
        mockReq.setRequestURI("/digital/createDigital");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(mockReq));

        when(digitalSessionService.createDigitalSession(any(DigitalSession.class))).thenReturn(123L);

        ResponseEntity<Long> resp = controller.createDigitalSession(req);
        assertEquals(HttpStatus.CREATED, resp.getStatusCode());
        assertEquals(123L, resp.getBody());
        assertEquals(URI.create("http://localhost/digital/createDigital/123"), resp.getHeaders().getLocation());
        verify(digitalSessionService, times(1)).createDigitalSession(any(DigitalSession.class));

        // cleanup attributes used for URI creation
        RequestContextHolder.resetRequestAttributes();

        // service throws -> BAD_REQUEST
        when(digitalSessionService.createDigitalSession(any(DigitalSession.class)))
                .thenThrow(new IllegalArgumentException("no user"));
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> controller.createDigitalSession(req));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertNotNull(ex.getReason());
        assertTrue(ex.getReason().contains("me@example.com"));
    }

    @Test
    void updateDigitalSession_success_and_serviceThrows() {
        CreateDigitalSessionRequest req = new CreateDigitalSessionRequest("user@x.com", "newdesc");

        // success (service returns boolean)
        when(digitalSessionService.updateDigitalSession(5L, req.getEmail(), req.getDescription()))
                .thenReturn(5L);
        ResponseEntity<Boolean> ok = controller.updateDigitalSession(5L, req);
        assertEquals(HttpStatus.OK, ok.getStatusCode());
        assertNotNull(ok.getBody());
        assertTrue(ok.getBody());
        verify(digitalSessionService, times(1)).updateDigitalSession(5L, req.getEmail(), req.getDescription());

        // throws -> BAD_REQUEST
        when(digitalSessionService.updateDigitalSession(6L, req.getEmail(), req.getDescription()))
                .thenThrow(new IllegalArgumentException("missing"));
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> controller.updateDigitalSession(6L, req));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertNotNull(ex.getReason());
        assertTrue(ex.getReason().contains("6"));
        assertTrue(ex.getReason().contains(req.getEmail()));
    }

    @Test
    void removeDigitalSession_success_and_serviceThrows() {
        // success
        doNothing().when(digitalSessionService).removeDigitalSession(7L);
        ResponseEntity<Boolean> ok = controller.removeDigitalSession(7L);
        assertEquals(HttpStatus.OK, ok.getStatusCode());
        assertNotNull(ok.getBody());
        verify(digitalSessionService, times(1)).removeDigitalSession(7L);

        // throws -> BAD_REQUEST
        doThrow(new IllegalArgumentException("no")).when(digitalSessionService).removeDigitalSession(8L);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> controller.removeDigitalSession(8L));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertNotNull(ex.getReason());
        assertTrue(ex.getReason().contains("8"));
    }
}
