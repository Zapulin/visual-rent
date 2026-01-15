package edu.uoc.epcsd.rental.domain.service;

public class ProductHasNoItemsException extends RuntimeException {
    private static final long serialVersionUID = 1L;

	public ProductHasNoItemsException(Long id) {
        super("Product with id '" + id + "' has no items available");
    }
}
