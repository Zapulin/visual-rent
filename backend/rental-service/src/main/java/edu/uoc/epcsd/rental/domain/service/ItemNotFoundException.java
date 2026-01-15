package edu.uoc.epcsd.rental.domain.service;

public class ItemNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;

	public ItemNotFoundException(String id) {
        super("Item with id '" + id + "' not found");
    }
}
