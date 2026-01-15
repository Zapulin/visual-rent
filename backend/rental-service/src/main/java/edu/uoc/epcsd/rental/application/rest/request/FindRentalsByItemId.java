package edu.uoc.epcsd.rental.application.rest.request;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public final class FindRentalsByItemId {

    private final Long itemId;

}
