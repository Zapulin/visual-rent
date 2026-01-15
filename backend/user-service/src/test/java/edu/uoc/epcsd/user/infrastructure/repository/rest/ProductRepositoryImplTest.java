package edu.uoc.epcsd.user.infrastructure.repository.rest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductRepositoryImplTest {

    @Mock
    private org.springframework.web.client.RestTemplate restTemplate;

    private ProductRepositoryImpl createWithUrl(String url) throws Exception {
        ProductRepositoryImpl impl = new ProductRepositoryImpl(restTemplate);
        Field f = ProductRepositoryImpl.class.getDeclaredField("productServiceUrl");
        f.setAccessible(true);
        f.set(impl, url);
        return impl;
    }

    @Test
    void existsById_returns_true_when_response_is_ok() throws Exception {
        Long id = 10L;
        String url = "http://products/{id}";
        ProductRepositoryImpl impl = createWithUrl(url);

        GetProductResponse body = new GetProductResponse(); // content not used by method
        ResponseEntity<GetProductResponse> ok = new ResponseEntity<>(body, HttpStatus.OK);

        when(restTemplate.getForEntity(url, GetProductResponse.class, id)).thenReturn(ok);

        boolean exists = impl.existsById(id);

        assertTrue(exists);
        verify(restTemplate).getForEntity(url, GetProductResponse.class, id);
    }

    @Test
    void existsById_returns_false_when_response_is_not_found() throws Exception {
        Long id = 20L;
        String url = "http://products/{id}";
        ProductRepositoryImpl impl = createWithUrl(url);

        ResponseEntity<GetProductResponse> notFound = new ResponseEntity<>(HttpStatus.NOT_FOUND);

        when(restTemplate.getForEntity(url, GetProductResponse.class, id)).thenReturn(notFound);

        boolean exists = impl.existsById(id);

        assertFalse(exists);
        verify(restTemplate).getForEntity(url, GetProductResponse.class, id);
    }

    @Test
    void existsById_throws_when_response_is_other_status() throws Exception {
        Long id = 30L;
        String url = "http://products/{id}";
        ProductRepositoryImpl impl = createWithUrl(url);

        ResponseEntity<GetProductResponse> err = new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);

        when(restTemplate.getForEntity(url, GetProductResponse.class, id)).thenReturn(err);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> impl.existsById(id));
        assertTrue(ex.getMessage().contains(String.valueOf(id)));
        verify(restTemplate).getForEntity(url, GetProductResponse.class, id);
    }
}
