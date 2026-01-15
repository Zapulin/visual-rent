package edu.uoc.epcsd.rental.infrastructure.repository.rest;

import lombok.*;

@ToString
@Getter
@Setter
@EqualsAndHashCode
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GetItemResponse {

    private String serialNumber;

    private String status;

    private Long productId;

    public Boolean isOperational() {
        return this.status != null && this.status.equalsIgnoreCase("OPERATIONAL");
    }

}
