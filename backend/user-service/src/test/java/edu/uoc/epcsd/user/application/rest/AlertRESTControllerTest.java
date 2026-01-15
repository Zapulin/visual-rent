package edu.uoc.epcsd.user.application.rest;

import edu.uoc.epcsd.user.application.rest.request.CreateAlertRequest;
import edu.uoc.epcsd.user.domain.Alert;
import edu.uoc.epcsd.user.domain.service.AlertService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.client.RestClientException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlertRESTControllerTest {

    @Mock
    private AlertService alertService;

    @InjectMocks
    private AlertRESTController controller;

    @Test
    void getAllAlerts_returns_service_list() {
        Alert a = Alert.builder().productId(1L).userId(2L).from(LocalDate.now()).to(LocalDate.now()).build();
        when(alertService.findAllAlerts()).thenReturn(List.of(a));

        List<Alert> res = controller.getAllAlerts();

        assertNotNull(res);
        assertEquals(1, res.size());
        assertSame(a, res.get(0));
        verify(alertService).findAllAlerts();
    }

    @Test
    void getAlertById_found_and_notFound() {
        Alert a = Alert.builder().productId(1L).userId(2L).from(LocalDate.now()).to(LocalDate.now()).build();
        when(alertService.findAlertById(10L)).thenReturn(Optional.of(a));
        when(alertService.findAlertById(20L)).thenReturn(Optional.empty());

        var found = controller.getAlertById(10L);
        assertEquals(200, found.getStatusCodeValue());
        assertSame(a, found.getBody());

        var notFound = controller.getAlertById(20L);
        assertEquals(404, notFound.getStatusCodeValue());
        assertNull(notFound.getBody());

        verify(alertService, times(2)).findAlertById(anyLong());
    }

    @Test
    void getAlertsByProductAndDate_and_byUserAndInterval_delegate_to_service() {
        LocalDate date = LocalDate.of(2025, 1, 1);
        Alert a = Alert.builder().productId(5L).userId(7L).from(date).to(date).build();

        when(alertService.findAlertsByProductAndDate(5L, date)).thenReturn(List.of(a));
        when(alertService.findAlertsByUserAndInterval(7L, date, date)).thenReturn(List.of(a));

        var byProduct = controller.getAlertsByProductAndDate(5L, date);
        var byUser = controller.getAlertsByUserAndInterval(7L, date, date);

        assertEquals(1, byProduct.size());
        assertEquals(1, byUser.size());
        assertSame(a, byProduct.get(0));
        assertSame(a, byUser.get(0));

        verify(alertService).findAlertsByProductAndDate(5L, date);
        verify(alertService).findAlertsByUserAndInterval(7L, date, date);
    }

    @Test
    void createAlert_success_returns_created_with_location_and_body() {
        Long productId = 11L;
        Long userId = 22L;
        LocalDate from = LocalDate.of(2025, 2, 1);
        LocalDate to = LocalDate.of(2025, 2, 28);
        CreateAlertRequest req = new CreateAlertRequest(productId, userId, from, to);

        when(alertService.createAlert(any(Alert.class))).thenReturn(555L);

        // Bind a mock request so ServletUriComponentsBuilder.fromCurrentRequest() has a current request
        MockHttpServletRequest servletRequest = new MockHttpServletRequest();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(servletRequest));
        try {
            var resp = controller.createAlert(req);

            assertEquals(201, resp.getStatusCodeValue());
            assertEquals(555L, resp.getBody());
            URI location = resp.getHeaders().getLocation();
            assertNotNull(location);
            assertTrue(location.toString().endsWith("/555"));

            ArgumentCaptor<Alert> captor = ArgumentCaptor.forClass(Alert.class);
            verify(alertService).createAlert(captor.capture());
            Alert passed = captor.getValue();
            assertEquals(productId, passed.getProductId());
            assertEquals(userId, passed.getUserId());
            assertEquals(from, passed.getFrom());
            assertEquals(to, passed.getTo());
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    void createAlert_throws_bad_request_on_illegal_argument_for_user() {
        Long productId = 3L;
        Long userId = 99L;
        CreateAlertRequest req = new CreateAlertRequest(productId, userId, LocalDate.now(), LocalDate.now());
        when(alertService.createAlert(any(Alert.class))).thenThrow(new IllegalArgumentException("no user"));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> controller.createAlert(req));
        assertEquals(org.springframework.http.HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("The specified userId " + userId + " does not exist.", ex.getReason());
    }

    @Test
    void createAlert_throws_bad_request_on_rest_client_exception_for_product() {
        Long productId = 77L;
        Long userId = 44L;
        CreateAlertRequest req = new CreateAlertRequest(productId, userId, LocalDate.now(), LocalDate.now());
        when(alertService.createAlert(any(Alert.class))).thenThrow(new RestClientException("no product"));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> controller.createAlert(req));
        assertEquals(org.springframework.http.HttpStatus.BAD_REQUEST, ex.getStatus());
        assertEquals("The specified productId " + productId + " does not exist.", ex.getReason());
    }
}
