package edu.uoc.epcsd.rental.infrastructure.repository.rest;

import edu.uoc.epcsd.rental.domain.service.ItemNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemRepositoryImplTest {

    @Mock
    private RestTemplate restTemplate;

    private ItemRepositoryImpl repository;

    @BeforeEach
    void setUp() throws Exception {
        repository = new ItemRepositoryImpl(restTemplate);
        // set the private @Value field
        Field f = ItemRepositoryImpl.class.getDeclaredField("itemServiceUrl");
        f.setAccessible(true);
        f.set(repository, "http://productcatalog/items/{id}");
    }

    @Test
    void existsById_returns_true_when_service_returns_ok() {
        GetItemResponse resp = GetItemResponse.builder().status("OPERATIONAL").build();
        when(restTemplate.getForEntity(anyString(), eq(GetItemResponse.class), anyString()))
                .thenReturn(ResponseEntity.ok(resp));

        assertTrue(repository.existsById("ITEM-1"));

        verify(restTemplate, times(1))
                .getForEntity(anyString(), eq(GetItemResponse.class), eq("ITEM-1"));
    }

    @Test
    void existsById_throws_ItemNotFoundException_when_rest_template_throws() {
        when(restTemplate.getForEntity(anyString(), eq(GetItemResponse.class), anyString()))
                .thenThrow(new RestClientException("not reachable"));

        assertThrows(ItemNotFoundException.class, () -> repository.existsById("MISSING"));

        verify(restTemplate, times(1))
                .getForEntity(anyString(), eq(GetItemResponse.class), eq("MISSING"));
    }

    @Test
    void isOperational_returns_true_when_status_is_operational() {
        GetItemResponse resp = GetItemResponse.builder().status("OPERATIONAL").build();
        when(restTemplate.getForEntity(anyString(), eq(GetItemResponse.class), anyString()))
                .thenReturn(ResponseEntity.ok(resp));

        assertTrue(repository.isOperational("ITEM-OP"));

        verify(restTemplate, times(1))
                .getForEntity(anyString(), eq(GetItemResponse.class), eq("ITEM-OP"));
    }

    @Test
    void isOperational_throws_ItemNotFoundException_when_status_not_operational() {
        // implementation throws ItemNotOperationalException internally but catches it and rethrows ItemNotFoundException
        GetItemResponse resp = GetItemResponse.builder().status("DOWN").build();
        when(restTemplate.getForEntity(anyString(), eq(GetItemResponse.class), anyString()))
                .thenReturn(ResponseEntity.ok(resp));

        assertThrows(ItemNotFoundException.class, () -> repository.isOperational("ITEM-DOWN"));

        verify(restTemplate, times(1))
                .getForEntity(anyString(), eq(GetItemResponse.class), eq("ITEM-DOWN"));
    }

    @Test
    void isOperational_throws_ItemNotFoundException_when_body_is_null() {
        when(restTemplate.getForEntity(anyString(), eq(GetItemResponse.class), anyString()))
                .thenReturn(ResponseEntity.ok(null));

        assertThrows(ItemNotFoundException.class, () -> repository.isOperational("ITEM-NULL"));

        verify(restTemplate, times(1))
                .getForEntity(anyString(), eq(GetItemResponse.class), eq("ITEM-NULL"));
    }

    @Test
    void isOperational_throws_ItemNotFoundException_when_rest_template_throws() {
        when(restTemplate.getForEntity(anyString(), eq(GetItemResponse.class), anyString()))
                .thenThrow(new RestClientException("connection error"));

        assertThrows(ItemNotFoundException.class, () -> repository.isOperational("ITEM-ERR"));

        verify(restTemplate, times(1))
                .getForEntity(anyString(), eq(GetItemResponse.class), eq("ITEM-ERR"));
    }
}
