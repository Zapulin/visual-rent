package edu.uoc.epcsd.digital.application.rest;

import edu.uoc.epcsd.digital.application.rest.request.CreateDigitalItemRequest;
import edu.uoc.epcsd.digital.domain.DigitalItem;
import edu.uoc.epcsd.digital.domain.service.DigitalItemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DigitalItemRESTControllerTest {

    private DigitalItemService digitalItemService;
    private DigitalItemRESTController controller;

    @BeforeEach
    void setUp() {
        digitalItemService = Mockito.mock(DigitalItemService.class);
        controller = new DigitalItemRESTController(digitalItemService);
    }

    @Test
    void getAllDigitalItem_returns_list_from_service() {
        DigitalItem a = Mockito.mock(DigitalItem.class);
        DigitalItem b = Mockito.mock(DigitalItem.class);
        when(digitalItemService.findAllDigitalItem()).thenReturn(Arrays.asList(a, b));

        List<DigitalItem> result = controller.getAllDigitalItem();

        assertEquals(2, result.size());
        assertSame(a, result.get(0));
        assertSame(b, result.get(1));
        verify(digitalItemService, times(1)).findAllDigitalItem();
    }

    @Test
    void getDigitalItemById_found_and_not_found() {
        DigitalItem item = Mockito.mock(DigitalItem.class);
        when(digitalItemService.getDigitalItemById(1L)).thenReturn(Optional.of(item));
        when(digitalItemService.getDigitalItemById(2L)).thenReturn(Optional.empty());

        ResponseEntity<DigitalItem> found = controller.getDigitalItemById(1L);
        assertEquals(HttpStatus.OK, found.getStatusCode());
        assertSame(item, found.getBody());

        ResponseEntity<DigitalItem> notFound = controller.getDigitalItemById(2L);
        assertEquals(HttpStatus.NOT_FOUND, notFound.getStatusCode());
        assertNull(notFound.getBody());

        verify(digitalItemService, times(2)).getDigitalItemById(anyLong());
    }

    @Test
    void findDigitalItemBySession_delegates_to_service() {
        DigitalItem item = Mockito.mock(DigitalItem.class);
        when(digitalItemService.findDigitalItemBySession(5L)).thenReturn(Collections.singletonList(item));

        List<DigitalItem> result = controller.findDigitalItemBySession(5L);
        assertEquals(1, result.size());
        assertSame(item, result.get(0));
        verify(digitalItemService, times(1)).findDigitalItemBySession(5L);
    }

    @Test
    void addDigitalItem_success_and_not_found_after_add() {
        CreateDigitalItemRequest req = new CreateDigitalItemRequest(
                10L, "desc", 1L, 2L, "link"
        );

        DigitalItem item = Mockito.mock(DigitalItem.class);

        // Bind a mock request so ServletUriComponentsBuilder.fromCurrentRequest() can find a current request
        org.springframework.mock.web.MockHttpServletRequest mockRequest = new org.springframework.mock.web.MockHttpServletRequest();
        org.springframework.web.context.request.RequestContextHolder.setRequestAttributes(
                new org.springframework.web.context.request.ServletRequestAttributes(mockRequest)
        );

        // Successful add and retrieval
        when(digitalItemService.addDigitalItem(any())).thenReturn(100L);
        when(digitalItemService.getDigitalItemById(100L)).thenReturn(Optional.of(item));

        ResponseEntity<DigitalItem> created = controller.addDigitalItem(req);
        assertEquals(HttpStatus.CREATED, created.getStatusCode());
        assertSame(item, created.getBody());
        verify(digitalItemService, times(1)).addDigitalItem(any());
        verify(digitalItemService, times(1)).getDigitalItemById(100L);

        // Add succeeds but retrieval returns empty -> NOT_FOUND
        when(digitalItemService.addDigitalItem(any())).thenReturn(101L);
        when(digitalItemService.getDigitalItemById(101L)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> controller.addDigitalItem(req));

        // cleanup request attributes to avoid leaking to other tests
        org.springframework.web.context.request.RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void addDigitalItem_serviceThrows_illegalArgument_leads_to_badRequest() {
        CreateDigitalItemRequest req = new CreateDigitalItemRequest(
                99L, "desc", 1L, 2L, "link"
        );

        when(digitalItemService.addDigitalItem(any())).thenThrow(new IllegalArgumentException("no session"));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> controller.addDigitalItem(req));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertNotNull(ex.getReason());
        assertTrue(ex.getReason().contains("The specified digital session ID"));
        assertTrue(ex.getReason().contains("99"));
    }

    @Test
    void updateDigitalItem_success_and_serviceThrows() {
        CreateDigitalItemRequest req = new CreateDigitalItemRequest(
                1L, "newdesc", 10L, 20L, "newlink"
        );

        // success: service returns true (method is non-void)
        when(digitalItemService.updateDigitalItem(5L, req.getDescription(), req.getLink(), req.getLat(), req.getLon())).thenReturn(5L);
        ResponseEntity<Boolean> resp = controller.updateDigitalItem(5L, req);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertNotNull(resp.getBody());
        verify(digitalItemService, times(1)).updateDigitalItem(5L, req.getDescription(), req.getLink(), req.getLat(), req.getLon());

        // throws -> BAD_REQUEST
        when(digitalItemService.updateDigitalItem(6L, req.getDescription(), req.getLink(), req.getLat(), req.getLon()))
                .thenThrow(new IllegalArgumentException("missing"));
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> controller.updateDigitalItem(6L, req));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertNotNull(ex.getReason());
        assertTrue(ex.getReason().contains("The specified ID"));
        assertTrue(ex.getReason().contains("6"));
    }

    @Test
    void setApproveRejectDrop_digitalItem_paths_success_and_errors() {
        // setDigitalItemForReview success
        doNothing().when(digitalItemService).setDigitalItemForReview(7L);
        ResponseEntity<Boolean> r1 = controller.setDigitalItemForReview(7L);
        assertEquals(HttpStatus.OK, r1.getStatusCode());
        assertNotNull(r1.getBody());

        // approvePendingDigitalItem success
        doNothing().when(digitalItemService).approvePendingDigitalItem(8L);
        ResponseEntity<Boolean> r2 = controller.approvePendingDigitalItem(8L);
        assertEquals(HttpStatus.OK, r2.getStatusCode());
        assertNotNull(r2.getBody());

        // rejectPendingDigitalItem success
        doNothing().when(digitalItemService).rejectPendingDigitalItem(9L);
        ResponseEntity<Boolean> r3 = controller.rejectPendingDigitalItem(9L);
        assertEquals(HttpStatus.OK, r3.getStatusCode());
        assertNotNull(r3.getBody());

        // dropDigitalItem success
        doNothing().when(digitalItemService).dropDigitalItem(11L);
        ResponseEntity<Boolean> r4 = controller.dropDigitalItem(11L);
        assertEquals(HttpStatus.OK, r4.getStatusCode());
        assertNotNull(r4.getBody());

        // now force IllegalArgumentException for each and assert BAD_REQUEST
        doThrow(new IllegalArgumentException("no")).when(digitalItemService).setDigitalItemForReview(12L);
        ResponseStatusException ex1 = assertThrows(ResponseStatusException.class, () -> controller.setDigitalItemForReview(12L));
        assertEquals(HttpStatus.BAD_REQUEST, ex1.getStatus());
        assertNotNull(ex1.getReason());
        assertTrue(ex1.getReason().contains("The specified DigitalItem id"));

        doThrow(new IllegalArgumentException("no")).when(digitalItemService).approvePendingDigitalItem(13L);
        ResponseStatusException ex2 = assertThrows(ResponseStatusException.class, () -> controller.approvePendingDigitalItem(13L));
        assertEquals(HttpStatus.BAD_REQUEST, ex2.getStatus());
        assertNotNull(ex2.getReason());
        assertTrue(ex2.getReason().contains("The specified DigitalItem id"));

        doThrow(new IllegalArgumentException("no")).when(digitalItemService).rejectPendingDigitalItem(14L);
        ResponseStatusException ex3 = assertThrows(ResponseStatusException.class, () -> controller.rejectPendingDigitalItem(14L));
        assertEquals(HttpStatus.BAD_REQUEST, ex3.getStatus());
        assertNotNull(ex3.getReason());
        assertTrue(ex3.getReason().contains("The specified DigitalItem id"));

        doThrow(new IllegalArgumentException("no")).when(digitalItemService).dropDigitalItem(15L);
        ResponseStatusException ex4 = assertThrows(ResponseStatusException.class, () -> controller.dropDigitalItem(15L));
        assertEquals(HttpStatus.BAD_REQUEST, ex4.getStatus());
        assertNotNull(ex4.getReason());
        assertTrue(ex4.getReason().contains("The specified DigitalItem id"));
    }
}
