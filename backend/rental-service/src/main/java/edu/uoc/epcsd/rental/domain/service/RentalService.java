package edu.uoc.epcsd.rental.domain.service;

import edu.uoc.epcsd.rental.domain.Rental;

import java.util.List;
import java.util.Optional;

public interface RentalService {

    List<Rental> findAllRentals();

    Optional<Rental> findRentalById(Long id);

    List<Rental> findRentalsByUser(Long userId);

    List<Rental> findRentalsByItem(String itemId);

    Boolean isProductAvailable(Long productId, String startDate, String endDate);

    Long createRental(Rental rental);

    void deleteRental(Long id);

}
