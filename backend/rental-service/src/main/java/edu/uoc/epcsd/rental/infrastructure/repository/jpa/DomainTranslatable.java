package edu.uoc.epcsd.rental.infrastructure.repository.jpa;

public interface DomainTranslatable<T> {

    T toDomain();

}
