package edu.uoc.epcsd.rental.application.rest.response;


import edu.uoc.epcsd.rental.domain.Rental;
import lombok.*;

@ToString
@Getter
@Setter
@EqualsAndHashCode
@Builder
@AllArgsConstructor
public final class GetRentalResponse {

    private final Long id;

    private final Long userId;

    private final String itemId;

    private final String startDate;

    private final String endDate;

    public static GetRentalResponse fromDomain(Rental rental) {
        return GetRentalResponse.builder()
                .id(rental.getId())
                .userId(rental.getUserId())
                .itemId(rental.getItemId())
                .startDate(rental.getStartDate())
                .endDate(rental.getEndDate())
                .build();
    }

}
