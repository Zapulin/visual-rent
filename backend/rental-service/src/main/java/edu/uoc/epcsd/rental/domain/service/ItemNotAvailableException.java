package edu.uoc.epcsd.rental.domain.service;

public class ItemNotAvailableException extends RuntimeException {
    private static final long serialVersionUID = 1L;

	public ItemNotAvailableException(String id, String from, String to) {
        super("Item with id '" + id + "' is not available from " + from + " to " + to);
    }
}
