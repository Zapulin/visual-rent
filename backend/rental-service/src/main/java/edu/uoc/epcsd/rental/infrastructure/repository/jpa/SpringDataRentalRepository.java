package edu.uoc.epcsd.rental.infrastructure.repository.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SpringDataRentalRepository extends JpaRepository<RentalEntity, Long> {

    public Optional<RentalEntity> findRentalEntityById(Long id);

    public List<RentalEntity> findRentalEntitiesByUserId(Long userId);

    public List<RentalEntity> findRentalEntitiesByItemId(String itemId);

}
