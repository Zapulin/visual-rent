package edu.uoc.epcsd.notification.application.rest;

import edu.uoc.epcsd.notification.application.rest.dto.NotificationDto;
import edu.uoc.epcsd.notification.domain.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationController.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NotificationService notificationService;

    // Mock RestTemplateBuilder so ApplicationConfiguration's RestTemplate bean can be created in slice tests
    @MockBean
    private RestTemplateBuilder restTemplateBuilder;

    @BeforeEach
    void setup() {
        // Ensure the mocked RestTemplateBuilder returns a real RestTemplate when build() is called
        when(restTemplateBuilder.build()).thenReturn(new RestTemplate());
    }

    @Test
    void getNotifications_returnsList() throws Exception {
        var dto = new NotificationDto(1L, "m", "t", false, Instant.now());
        when(notificationService.getNotificationsForUser(5L)).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/users/5/notifications").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void deleteNotification_noContent() throws Exception {
        Mockito.doNothing().when(notificationService).deleteNotification(5L, 10L);

        mockMvc.perform(delete("/api/users/5/notifications/10")).andExpect(status().isNoContent());
    }
}
