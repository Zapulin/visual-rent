package edu.uoc.epcsd.digital.application.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.uoc.epcsd.digital.application.rest.request.CreateDigitalSessionRequest;
import edu.uoc.epcsd.digital.domain.DigitalSession;
import edu.uoc.epcsd.digital.domain.service.DigitalSessionService;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.sql.init.mode=never")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DigitalSessionRESTControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DigitalSessionService digitalSessionService;

    private final ObjectMapper mapper = new ObjectMapper();

    private DigitalSession sampleSession() {
        // build a DigitalSession with fields used by controller/json assertions
        return DigitalSession.builder()
                .id(3L)
                .email("user@example.com")
                .description("A meaningful description")
                .build();
    }

    @Test
    void getAllDigitalSession_returnsList() throws Exception {
        DigitalSession a = sampleSession();
        DigitalSession b = sampleSession();
        when(digitalSessionService.findAllDigitalSession()).thenReturn(Arrays.asList(a, b));

        mockMvc.perform(get("/digital/allDigital"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", Matchers.is(2)))
                .andExpect(jsonPath("$[0].email", Matchers.is("user@example.com")))
                .andExpect(jsonPath("$[1].description", Matchers.is("A meaningful description")));
    }

    @Test
    void getDigitalSessionById_found_and_not_found() throws Exception {
        DigitalSession session = sampleSession();
        when(digitalSessionService.getDigitalSessionById(1L)).thenReturn(Optional.of(session));
        when(digitalSessionService.getDigitalSessionById(2L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/digital/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email", Matchers.is("user@example.com")))
                .andExpect(jsonPath("$.description", Matchers.is("A meaningful description")));

        mockMvc.perform(get("/digital/2"))
                .andExpect(status().isNotFound());
    }

    @Test
    void findDigitalSessionByUser_delegates_to_service() throws Exception {
        DigitalSession session = sampleSession();
        when(digitalSessionService.findDigitalSessionByUser("user@example.com")).thenReturn(Collections.singletonList(session));

        mockMvc.perform(get("/digital/digitalByUser").param("email", "user@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", Matchers.is(1)))
                .andExpect(jsonPath("$[0].id", Matchers.is(3)));
    }

    @Test
    void createDigitalSession_success_and_serviceThrows() throws Exception {
        CreateDigitalSessionRequest req = new CreateDigitalSessionRequest("user@example.com", "desc");
        when(digitalSessionService.createDigitalSession(any(DigitalSession.class))).thenReturn(10L);

        mockMvc.perform(post("/digital/createDigital")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", Matchers.containsString("/digital/createDigital/10")))
                .andExpect(jsonPath("$", Matchers.is(10)));

        // service throws -> BAD_REQUEST with message containing email
        when(digitalSessionService.createDigitalSession(any(DigitalSession.class)))
                .thenThrow(new IllegalArgumentException("no user"));
        mockMvc.perform(post("/digital/createDigital")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(status().reason(Matchers.containsString("user@example.com")));
    }

    @Test
    void updateDigitalSession_success_and_serviceThrows() throws Exception {
        CreateDigitalSessionRequest req = new CreateDigitalSessionRequest("user@example.com", "newdesc");

        when(digitalSessionService.updateDigitalSession(5L, req.getEmail(), req.getDescription()))
                .thenReturn(5L);
        mockMvc.perform(put("/digital/updateDigital/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        when(digitalSessionService.updateDigitalSession(6L, req.getEmail(), req.getDescription()))
                .thenThrow(new IllegalArgumentException("missing"));
        mockMvc.perform(put("/digital/updateDigital/6")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(status().reason(Matchers.containsString("6")))
                .andExpect(status().reason(Matchers.containsString("user@example.com")));
    }

    @Test
    void removeDigitalSession_success_and_serviceThrows() throws Exception {
        // success for void method: use doNothing() or omit stubbing
        doNothing().when(digitalSessionService).removeDigitalSession(7L);
        mockMvc.perform(delete("/digital/removeDigital/7"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        // error for void method: use doThrow()
        doThrow(new IllegalArgumentException("no"))
                .when(digitalSessionService).removeDigitalSession(8L);
        mockMvc.perform(delete("/digital/removeDigital/8"))
                .andExpect(status().isBadRequest())
                .andExpect(status().reason(Matchers.containsString("8")));
    }
}
