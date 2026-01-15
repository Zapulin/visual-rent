package edu.uoc.epcsd.rental.infrastructure.repository.jpa;

import edu.uoc.epcsd.rental.domain.Rental;
import edu.uoc.epcsd.rental.domain.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.springframework.data.domain.ExampleMatcher.GenericPropertyMatchers.contains;

@Component
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class RentalRepositoryImpl implements RentalRepository {

    private final SpringDataRentalRepository jpaRepository;

    @Override
    public List<Rental> findAllRentals() {
        return jpaRepository.findAll().stream().map(RentalEntity::toDomain).collect(Collectors.toList());
    }

    @Override
    public Optional<Rental> findRentalById(Long id) {
        return jpaRepository.findById(id).map(RentalEntity::toDomain);
    }

    @Override
    public List<Rental> findRentalsByUser(Long userId) {
        return jpaRepository.findRentalEntitiesByUserId(userId).stream().map(RentalEntity::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Rental> findRentalsByItem(String itemId) {
        return jpaRepository.findRentalEntitiesByItemId(itemId).stream().map(RentalEntity::toDomain).collect(Collectors.toList());
    }

    @Override
    public Long createRental(Rental rental) {
        RentalEntity rentalEntity = RentalEntity.fromDomain(rental);

        return jpaRepository.save(rentalEntity).getId();
    }

    @Override
    public void deleteRental(Long id) {
        jpaRepository.deleteById(id);
    }
}
