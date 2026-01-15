package edu.uoc.epcsd.productcatalog.application.rest;

import edu.uoc.epcsd.productcatalog.application.rest.request.CreateItemRequest;
import edu.uoc.epcsd.productcatalog.domain.Item;
import edu.uoc.epcsd.productcatalog.domain.service.ItemService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.net.URI;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class ItemRESTControllerTest {

    @Mock
    ItemService itemService;

    @InjectMocks
    ItemRESTController controller;

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void getAllItems_delegatesToService_and_returnsList() {
        List<Item> expected = List.of(Item.builder().serialNumber("s1").productId(1L).build());
        when(itemService.findAllItems()).thenReturn(expected);

        List<Item> actual = controller.getAllItems();

        assertSame(expected, actual);
        verify(itemService).findAllItems();
    }

    @Test
    void getItemById_whenPresent_returnsOkWithBody() {
        Item item = Item.builder().serialNumber("s1").productId(2L).build();
        when(itemService.findBySerialNumber("s1")).thenReturn(Optional.of(item));

        ResponseEntity<Item> resp = controller.getItemById("s1");

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertSame(item, resp.getBody());
        verify(itemService).findBySerialNumber("s1");
    }

    @Test
    void getItemById_whenAbsent_returnsNotFound() {
        when(itemService.findBySerialNumber("missing")).thenReturn(Optional.empty());

        ResponseEntity<Item> resp = controller.getItemById("missing");

        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
        assertNull(resp.getBody());
        verify(itemService).findBySerialNumber("missing");
    }

    @Test
    void setOperationalItem_success_returnsUpdatedItem() {
        Item updated = Item.builder().serialNumber("s2").productId(3L).build();
        when(itemService.setOperational("s2", true)).thenReturn(updated);

        ResponseEntity<Item> resp = controller.setOperationalItem("s2", true);

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertSame(updated, resp.getBody());
        verify(itemService).setOperational("s2", true);
    }

    @Test
    void setOperationalItem_whenServiceThrows_translatesToNotFoundResponseStatusException() {
        when(itemService.setOperational("nope", false)).thenThrow(new IllegalArgumentException("no such"));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> controller.setOperationalItem("nope", false));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        assertTrue(ex.getReason().contains("The specified item serial number 'nope' does not exist."));
        verify(itemService).setOperational("nope", false);
    }

    @Test
    void createItem_success_returnsCreatedWithLocationAndBody() {
        // prepare current request for ServletUriComponentsBuilder
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.setRequestURI("/items");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(req));

        CreateItemRequest create = new CreateItemRequest(10L, "sn1");
        when(itemService.createItem(10L, "sn1")).thenReturn("sn1");

        ResponseEntity<String> resp = controller.createItem(create);

        assertEquals(HttpStatus.CREATED, resp.getStatusCode());
        assertEquals("sn1", resp.getBody());
        URI location = resp.getHeaders().getLocation();
        assertNotNull(location);
        assertEquals("/items/sn1", location.getPath());
        verify(itemService).createItem(10L, "sn1");
    }

    @Test
    void createItem_whenServiceThrows_translatesToNotFoundResponseStatusException() {
        CreateItemRequest create = new CreateItemRequest(99L, "x");
        when(itemService.createItem(99L, "x")).thenThrow(new IllegalArgumentException("no product"));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> controller.createItem(create));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        assertTrue(ex.getReason().contains("The specified product id 99 does not exist."));
        verify(itemService).createItem(99L, "x");
    }
}
