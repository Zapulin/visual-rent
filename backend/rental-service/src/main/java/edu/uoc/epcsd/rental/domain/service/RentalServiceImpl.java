package edu.uoc.epcsd.rental.domain.service;

import edu.uoc.epcsd.rental.domain.Rental;
import edu.uoc.epcsd.rental.domain.repository.RentalRepository;
import edu.uoc.epcsd.rental.infrastructure.repository.rest.ItemRepositoryImpl;
import edu.uoc.epcsd.rental.infrastructure.repository.rest.ProductRepositoryImpl;
import edu.uoc.epcsd.rental.infrastructure.repository.rest.UserRepositoryImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Log4j2
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@Service
public class RentalServiceImpl implements RentalService {

    private final RentalRepository rentalRepository;

    private final UserRepositoryImpl userRepositoryImpl;
    private final ItemRepositoryImpl itemRepositoryImpl;
    private final ProductRepositoryImpl productRepositoryImpl;

    public List<Rental> findAllRentals() {
        return rentalRepository.findAllRentals();
    }

    public Optional<Rental> findRentalById(Long id) {
        return rentalRepository.findRentalById(id);
    }

    public List<Rental> findRentalsByUser(Long userId) {
        return rentalRepository.findRentalsByUser(userId);
    }

    public List<Rental> findRentalsByItem(String itemId) {
        return rentalRepository.findRentalsByItem(itemId);
    }

    public Boolean isProductAvailable(Long productId, String startDate, String endDate) {
        List<String> itemIds = productRepositoryImpl.getOperationalItems(productId);

        String newRentFrom = startDate;
        String newRentUntil = endDate;

        // Swap dates if they are in the wrong order
        if (newRentFrom.compareTo(newRentUntil) >= 0) {
            String temp = newRentFrom;
            newRentFrom = newRentUntil;
            newRentUntil = temp;
        }

        String rentedFrom;
        String rentedUntil;

        for (String itemId : itemIds) {
            List<Rental> itemRentals = rentalRepository.findRentalsByItem(itemId);
            rentedFrom = null;
            rentedUntil = null;
            for (Rental itemRental : itemRentals) {
                rentedFrom = itemRental.getStartDate();
                rentedUntil = itemRental.getEndDate();

                // CompareTo returns less than 0 if first date is before second date
                if (!(newRentFrom.compareTo(rentedFrom) < 0 && newRentUntil.compareTo(rentedFrom) < 0) && !(newRentFrom.compareTo(rentedUntil) > 0 && newRentUntil.compareTo(rentedUntil) > 0)) {
                    break;
                }
            }
            // If we finished checking all rentals for this item, it means it's available
            if (rentedFrom == null || (newRentFrom.compareTo(rentedFrom) < 0 && newRentUntil.compareTo(rentedFrom) < 0) || (newRentFrom.compareTo(rentedUntil) > 0 && newRentUntil.compareTo(rentedUntil) > 0)) {
                return true;
            }
        }

        return false;
    }

    public Long createRental(Rental rental) {
        return rentalRepository.createRental(rental);
    }

    public void deleteRental(Long id) { rentalRepository.deleteRental(id); }
}
