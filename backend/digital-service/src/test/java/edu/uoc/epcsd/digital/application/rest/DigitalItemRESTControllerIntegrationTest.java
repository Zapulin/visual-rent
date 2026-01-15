package edu.uoc.epcsd.digital.application.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.uoc.epcsd.digital.application.rest.request.CreateDigitalItemRequest;
import edu.uoc.epcsd.digital.domain.DigitalItem;
import edu.uoc.epcsd.digital.domain.service.DigitalItemService;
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

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.sql.init.mode=never")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DigitalItemRESTControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DigitalItemService digitalItemService;

    private final ObjectMapper mapper = new ObjectMapper();

    private DigitalItem sampleItem() {
        // build a DigitalItem with fields used by controller
        return DigitalItem.builder()
                .digitalsessionid(3L)
                .description("mydesc")
                .lat(10L)
                .lon(20L)
                .link("http://x")
                .build();
    }

    @Test
    void getAllDigitalItem_returnsList() throws Exception {
        DigitalItem a = sampleItem();
        DigitalItem b = sampleItem();
        when(digitalItemService.findAllDigitalItem()).thenReturn(Arrays.asList(a, b));

        mockMvc.perform(get("/digitalItem/allItems"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", Matchers.is(2)))
                .andExpect(jsonPath("$[0].description", Matchers.is("mydesc")))
                .andExpect(jsonPath("$[1].link", Matchers.is("http://x")));
    }

    @Test
    void getDigitalItemById_found_and_not_found() throws Exception {
        DigitalItem item = sampleItem();
        when(digitalItemService.getDigitalItemById(1L)).thenReturn(Optional.of(item));
        when(digitalItemService.getDigitalItemById(2L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/digitalItem/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description", Matchers.is("mydesc")));

        mockMvc.perform(get("/digitalItem/2"))
                .andExpect(status().isNotFound());
    }

    @Test
    void findDigitalItemBySession_delegates_to_service() throws Exception {
        DigitalItem item = sampleItem();
        when(digitalItemService.findDigitalItemBySession(5L)).thenReturn(Collections.singletonList(item));

        mockMvc.perform(get("/digitalItem/digitalItemBySession")
                        .param("digitalSessionId", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", Matchers.is(1)))
                .andExpect(jsonPath("$[0].digitalsessionid", Matchers.is(3)));
    }

    @Test
    void addDigitalItem_success_and_serviceThrows() throws Exception {
        CreateDigitalItemRequest req = new CreateDigitalItemRequest(3L, "mydesc", 10L, 20L, "http://x");
        DigitalItem returned = sampleItem();
        when(digitalItemService.addDigitalItem(any(DigitalItem.class))).thenReturn(10L);
        when(digitalItemService.getDigitalItemById(10L)).thenReturn(Optional.of(returned));

        mockMvc.perform(post("/digitalItem/addItem")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", Matchers.containsString("/digitalItem/addItem/10")))
                .andExpect(jsonPath("$.description", Matchers.is("mydesc")));

        // service throws -> BAD_REQUEST; assert on resolved exception message
        when(digitalItemService.addDigitalItem(any(DigitalItem.class)))
                .thenThrow(new IllegalArgumentException("The specified digital session ID 3 does not exist."));
        mockMvc.perform(post("/digitalItem/addItem")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(result -> {
                    String msg = result.getResolvedException() != null
                            ? result.getResolvedException().getMessage()
                            : result.getResponse().getContentAsString();
                    assertTrue(msg.contains("The specified digital session ID"));
                });
    }

    @Test
    void updateDigitalItem_success_and_serviceThrows() throws Exception {
        CreateDigitalItemRequest req = new CreateDigitalItemRequest(3L, "newdesc", 11L, 22L, "http://y");

        // success: no stubbing needed for void method
        mockMvc.perform(put("/digitalItem/updateItem/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        // error case: use doThrow for void method
        doThrow(new IllegalArgumentException("The specified ID 6 does not exist."))
                .when(digitalItemService)
                .updateDigitalItem(6L, req.getDescription(), req.getLink(), req.getLat(), req.getLon());

        mockMvc.perform(put("/digitalItem/updateItem/6")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(result -> {
                    String msg = result.getResolvedException() != null
                            ? result.getResolvedException().getMessage()
                            : result.getResponse().getContentAsString();
                    assertTrue(msg.contains("The specified ID 6"));
                });
    }

    @Test
    void setApproveRejectDrop_review_approve_reject_drop_success_and_serviceThrows() throws Exception {
        // review success: no stubbing needed for void method
        mockMvc.perform(patch("/digitalItem/reviewDigitalItem/7"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        // review error: use doThrow for void method
        doThrow(new IllegalArgumentException("The specified DigitalItem id 8 does not exist."))
                .when(digitalItemService).setDigitalItemForReview(8L);
        mockMvc.perform(patch("/digitalItem/reviewDigitalItem/8"))
                .andExpect(status().isBadRequest())
                .andExpect(result -> {
                    String msg = result.getResolvedException() != null
                            ? result.getResolvedException().getMessage()
                            : result.getResponse().getContentAsString();
                    assertTrue(msg.contains("The specified DigitalItem id 8"));
                });

        // approve success
        mockMvc.perform(patch("/digitalItem/approveDigitalItem/9"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        // approve error
        doThrow(new IllegalArgumentException("The specified DigitalItem id 10 does not exist."))
                .when(digitalItemService).approvePendingDigitalItem(10L);
        mockMvc.perform(patch("/digitalItem/approveDigitalItem/10"))
                .andExpect(status().isBadRequest())
                .andExpect(result -> {
                    String msg = result.getResolvedException() != null
                            ? result.getResolvedException().getMessage()
                            : result.getResponse().getContentAsString();
                    assertTrue(msg.contains("The specified DigitalItem id 10"));
                });

        // reject success
        mockMvc.perform(patch("/digitalItem/rejectDigitalItem/11"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        // reject error
        doThrow(new IllegalArgumentException("The specified DigitalItem id 12 does not exist."))
                .when(digitalItemService).rejectPendingDigitalItem(12L);
        mockMvc.perform(patch("/digitalItem/rejectDigitalItem/12"))
                .andExpect(status().isBadRequest())
                .andExpect(result -> {
                    String msg = result.getResolvedException() != null
                            ? result.getResolvedException().getMessage()
                            : result.getResponse().getContentAsString();
                    assertTrue(msg.contains("The specified DigitalItem id 12"));
                });

        // drop success
        mockMvc.perform(delete("/digitalItem/dropItem/13"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        // drop error
        doThrow(new IllegalArgumentException("The specified DigitalItem id 14 does not exist."))
                .when(digitalItemService).dropDigitalItem(14L);
        mockMvc.perform(delete("/digitalItem/dropItem/14"))
                .andExpect(status().isBadRequest())
                .andExpect(result -> {
                    String msg = result.getResolvedException() != null
                            ? result.getResolvedException().getMessage()
                            : result.getResponse().getContentAsString();
                    assertTrue(msg.contains("The specified DigitalItem id 14"));
                });
    }
}
