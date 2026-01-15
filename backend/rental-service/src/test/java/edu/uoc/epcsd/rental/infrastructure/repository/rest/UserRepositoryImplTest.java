package edu.uoc.epcsd.rental.infrastructure.repository.rest;

import edu.uoc.epcsd.rental.domain.service.UserNotFoundException;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserRepositoryImplTest {

    @Mock
    private RestTemplate restTemplate;

    private UserRepositoryImpl repository;

    @BeforeEach
    void setUp() throws Exception {
        repository = new UserRepositoryImpl(restTemplate);
        Field f = UserRepositoryImpl.class.getDeclaredField("userServiceUrl");
        f.setAccessible(true);
        f.set(repository, "http://userservice/users/{id}");
    }

    @Test
    void existsById_returns_true_when_restTemplate_returns_ok() {
        GetUserResponse resp = GetUserResponse.builder().id(1L).fullName("A").email("a@uoc.com").phoneNumber("111").build();
        when(restTemplate.getForEntity(anyString(), eq(GetUserResponse.class), anyLong()))
                .thenReturn(ResponseEntity.ok(resp));

        assertTrue(repository.existsById(1L));

        verify(restTemplate, times(1))
                .getForEntity("http://userservice/users/{id}", GetUserResponse.class, 1L);
    }

    @Test
    void existsById_throws_UserNotFoundException_when_restTemplate_throws() {
        when(restTemplate.getForEntity(anyString(), eq(GetUserResponse.class), anyLong()))
                .thenThrow(new RestClientException("down"));

        assertThrows(UserNotFoundException.class, () -> repository.existsById(42L));

        verify(restTemplate, times(1))
                .getForEntity("http://userservice/users/{id}", GetUserResponse.class, 42L);
    }
}
