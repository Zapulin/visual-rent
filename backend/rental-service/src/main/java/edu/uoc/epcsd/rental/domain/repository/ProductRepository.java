package edu.uoc.epcsd.rental.domain.repository;

import java.util.List;

public interface ProductRepository {
    List<String> getOperationalItems(Long id);
}
