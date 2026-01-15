package edu.uoc.epcsd.rental.domain.service;

public class ItemNotOperationalException extends RuntimeException {
    private static final long serialVersionUID = 1L;

	public ItemNotOperationalException(String id) {
        super("Item with id '" + id + "' is not operational");
    }
}
