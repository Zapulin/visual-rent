package edu.uoc.epcsd.rental.domain.service;

public class UserNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;

	public UserNotFoundException(Long userId) {
        super("User with id '" + userId + "' not found");
    }
}
