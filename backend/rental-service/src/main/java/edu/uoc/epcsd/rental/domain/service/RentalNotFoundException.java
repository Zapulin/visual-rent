package edu.uoc.epcsd.rental.domain.service;

public class RentalNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;

	public RentalNotFoundException(String id) {
        super("Rental with id '" + id + "' not found");
    }
}
