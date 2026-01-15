package edu.uoc.epcsd.rental.domain.repository;

public interface ItemRepository {
    boolean existsById(String id);
    boolean isOperational(String id);
}
