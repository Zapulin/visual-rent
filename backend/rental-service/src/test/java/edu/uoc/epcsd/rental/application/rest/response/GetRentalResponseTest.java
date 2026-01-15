package edu.uoc.epcsd.rental.application.rest.response;

import edu.uoc.epcsd.rental.domain.Rental;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GetRentalResponseTest {

    @Test
    void allArgsConstructor_and_getters_work() {
        GetRentalResponse resp = new GetRentalResponse(
                10L,
                20L,
                "item-42",
                "2026-01-01",
                "2026-01-05"
        );

        assertEquals(10L, resp.getId());
        assertEquals(20L, resp.getUserId());
        assertEquals("item-42", resp.getItemId());
        assertEquals("2026-01-01", resp.getStartDate());
        assertEquals("2026-01-05", resp.getEndDate());
    }

    @Test
    void builder_and_equals_hashCode_toString_and_inequality() {
        GetRentalResponse a = GetRentalResponse.builder()
                .id(1L)
                .userId(2L)
                .itemId("it-1")
                .startDate("2026-02-01")
                .endDate("2026-02-02")
                .build();

        GetRentalResponse b = GetRentalResponse.builder()
                .id(1L)
                .userId(2L)
                .itemId("it-1")
                .startDate("2026-02-01")
                .endDate("2026-02-02")
                .build();

        GetRentalResponse c = GetRentalResponse.builder()
                .id(99L)
                .userId(2L)
                .itemId("it-1")
                .startDate("2026-02-01")
                .endDate("2026-02-02")
                .build();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
        assertNotEquals(a.hashCode(), c.hashCode());

        String ts = a.toString();
        assertTrue(ts.contains("id=") && ts.contains("userId=") && ts.contains("itemId="));

        assertEquals(a, a);
        assertNotEquals(null, a);
        assertNotEquals("some string", a);
    }

    @Test
    void fromDomain_maps_all_fields() {
        Rental rental = Rental.builder()
                .id(55L)
                .userId(66L)
                .itemId("itm-55")
                .startDate("2026-03-01")
                .endDate("2026-03-10")
                .build();

        GetRentalResponse resp = GetRentalResponse.fromDomain(rental);

        assertNotNull(resp);
        assertEquals(55L, resp.getId());
        assertEquals(66L, resp.getUserId());
        assertEquals("itm-55", resp.getItemId());
        assertEquals("2026-03-01", resp.getStartDate());
        assertEquals("2026-03-10", resp.getEndDate());
    }
}
