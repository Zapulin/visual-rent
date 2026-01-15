package edu.uoc.epcsd.rental.domain.repository;

import edu.uoc.epcsd.rental.domain.Rental;

import java.util.List;
import java.util.Optional;

public interface RentalRepository {

    List<Rental> findAllRentals();

    Optional<Rental> findRentalById(Long id);

    List<Rental> findRentalsByUser(Long userId);

    List<Rental> findRentalsByItem(String itemId);

    Long createRental(Rental Rental);

    void deleteRental(Long id);
}
