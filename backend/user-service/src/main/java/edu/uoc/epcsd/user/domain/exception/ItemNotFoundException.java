package edu.uoc.epcsd.user.domain.exception;

public class ItemNotFoundException extends DomainException {
    private static final long serialVersionUID = 1L;

	public ItemNotFoundException(Long userId) {
        super("Item with id '" + userId + "' not found");
    }
}
