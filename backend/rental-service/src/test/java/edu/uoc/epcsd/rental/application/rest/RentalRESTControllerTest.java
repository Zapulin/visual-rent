package edu.uoc.epcsd.rental.application.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.uoc.epcsd.rental.application.rest.request.CreateRentalRequest;
import edu.uoc.epcsd.rental.application.rest.request.IsProductAvailableRequest;
import edu.uoc.epcsd.rental.domain.Rental;
import edu.uoc.epcsd.rental.domain.service.ItemNotOperationalException;
import edu.uoc.epcsd.rental.domain.service.RentalService;
import edu.uoc.epcsd.rental.infrastructure.repository.rest.ProductRepositoryImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;
import java.util.Optional;

import static java.util.Arrays.asList;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class RentalRESTControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private RentalService rentalService;

    @Mock
    private ProductRepositoryImpl productRepository;

    @InjectMocks
    private RentalRESTController controller;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void getAllRentals_returnsList() throws Exception {
        Rental r = Rental.builder().id(1L).userId(2L).itemId("it").startDate("2026-01-01").endDate("2026-01-02").build();
        when(rentalService.findAllRentals()).thenReturn(Collections.singletonList(r));

        mockMvc.perform(get("/rentals"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string(containsString("\"id\":1")));
    }

    @Test
    void getRentalById_found_and_notFound() throws Exception {
        Rental r = Rental.builder().id(5L).userId(7L).itemId("it5").startDate("2026-01-01").endDate("2026-01-02").build();
        when(rentalService.findRentalById(5L)).thenReturn(Optional.of(r));
        when(rentalService.findRentalById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/rentals/5"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"id\":5")))
                .andExpect(content().string(containsString("\"itemId\":\"it5\"")));

        mockMvc.perform(get("/rentals/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void findRentalsByUserId_success_and_illegalArgument() throws Exception {
        Rental r = Rental.builder().id(2L).userId(10L).itemId("it").startDate("s").endDate("e").build();
        when(rentalService.findRentalsByUser(10L)).thenReturn(Collections.singletonList(r));
        when(rentalService.findRentalsByUser(999L)).thenThrow(new IllegalArgumentException("no user"));

        mockMvc.perform(get("/rentals/searchByUser/10"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"id\":2")));

        mockMvc.perform(get("/rentals/searchByUser/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void findRentalsByItemId_success_and_illegalArgument() throws Exception {
        Rental r = Rental.builder().id(3L).userId(4L).itemId("itemX").startDate("s").endDate("e").build();
        when(rentalService.findRentalsByItem("itemX")).thenReturn(Collections.singletonList(r));
        when(rentalService.findRentalsByItem("bad")).thenThrow(new IllegalArgumentException("no item"));

        mockMvc.perform(get("/rentals/searchByItem/itemX"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"itemId\":\"itemX\"")));

        mockMvc.perform(get("/rentals/searchByItem/bad"))
                .andExpect(status().isNotFound());
    }

    @Test
    void isProductAvailable_returnsBoolean() throws Exception {
        IsProductAvailableRequest req = new IsProductAvailableRequest(11L, "2026-01-01", "2026-01-02");
        when(rentalService.isProductAvailable(11L, "2026-01-01", "2026-01-02")).thenReturn(true);

        mockMvc.perform(post("/rentals/isAvailable")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    void createRental_success_dateInversion_and_location_and_body() throws Exception {
        // request where start > end -> controller should swap
        CreateRentalRequest req = new CreateRentalRequest(100L, 50L, "2026-05-10", "2026-05-01");

        when(productRepository.getOperationalItems(50L)).thenReturn(asList("itA", "itB"));
        when(rentalService.findRentalsByItem("itA")).thenReturn(Collections.emptyList());
        when(rentalService.createRental(any(Rental.class))).thenReturn(123L);

        mockMvc.perform(post("/rentals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/rentals/123")))
                .andExpect(content().string(containsString("123")));

        // verify the rental passed to service has dates swapped (earlier first)
        ArgumentCaptor<Rental> captor = ArgumentCaptor.forClass(Rental.class);
        verify(rentalService).createRental(captor.capture());
        Rental passed = captor.getValue();
        assertEquals(100L, passed.getUserId());
        assertEquals("2026-05-01", passed.getStartDate());
        assertEquals("2026-05-10", passed.getEndDate());
        assertNotNull(passed.getItemId());
    }

    @Test
    void createRental_noOperationalItems_throwsNotFound() throws Exception {
        CreateRentalRequest req = new CreateRentalRequest(1L, 200L, "2026-01-01", "2026-01-02");
        when(productRepository.getOperationalItems(200L)).thenReturn(Collections.emptyList());

        mockMvc.perform(post("/rentals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound());
    }

    @Test
    void createRental_itemNotOperational_throwsBadRequest() throws Exception {
        CreateRentalRequest req = new CreateRentalRequest(1L, 300L, "2026-01-01", "2026-01-02");
        when(productRepository.getOperationalItems(300L)).thenThrow(new ItemNotOperationalException("itemX"));

        mockMvc.perform(post("/rentals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void removeRental_success_and_notFound() throws Exception {
        // success
        doNothing().when(rentalService).deleteRental(7L);
        mockMvc.perform(delete("/rentals/7"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        // not found
        doThrow(new IllegalArgumentException("no rental")).when(rentalService).deleteRental(99L);
        mockMvc.perform(delete("/rentals/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createRental_firstItemBusy_secondChosen() throws Exception {
        // request with correct ordering
        CreateRentalRequest req = new CreateRentalRequest(100L, 50L, "2026-05-01", "2026-05-10");

        when(productRepository.getOperationalItems(50L)).thenReturn(asList("itA", "itB"));

        // itA has an overlapping rental -> unavailable
        Rental busy = Rental.builder().id(1L).userId(2L).itemId("itA")
                .startDate("2026-05-05").endDate("2026-05-07").build();
        when(rentalService.findRentalsByItem("itA")).thenReturn(Collections.singletonList(busy));

        // itB is free
        when(rentalService.findRentalsByItem("itB")).thenReturn(Collections.emptyList());

        when(rentalService.createRental(any(Rental.class))).thenReturn(124L);

        mockMvc.perform(post("/rentals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/rentals/124")))
                .andExpect(content().string(containsString("124")));

        ArgumentCaptor<Rental> captor = ArgumentCaptor.forClass(Rental.class);
        verify(rentalService).createRental(captor.capture());
        Rental passed = captor.getValue();
        assertEquals(100L, passed.getUserId());
        assertEquals("2026-05-01", passed.getStartDate());
        assertEquals("2026-05-10", passed.getEndDate());
        assertEquals("itB", passed.getItemId());
    }

    @Test
    void createRental_allItemsBusy_returnsNotFound() throws Exception {
        CreateRentalRequest req = new CreateRentalRequest(1L, 60L, "2026-06-01", "2026-06-10");

        when(productRepository.getOperationalItems(60L)).thenReturn(asList("itX", "itY"));

        // Both items have overlapping rentals
        Rental busyX = Rental.builder().id(10L).userId(20L).itemId("itX")
                .startDate("2026-06-05").endDate("2026-06-08").build();
        Rental busyY = Rental.builder().id(11L).userId(21L).itemId("itY")
                .startDate("2026-06-03").endDate("2026-06-12").build();

        when(rentalService.findRentalsByItem("itX")).thenReturn(Collections.singletonList(busyX));
        when(rentalService.findRentalsByItem("itY")).thenReturn(Collections.singletonList(busyY));

        mockMvc.perform(post("/rentals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound());
    }
}
