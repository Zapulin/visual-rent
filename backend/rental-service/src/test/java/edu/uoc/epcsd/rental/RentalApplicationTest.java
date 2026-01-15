package edu.uoc.epcsd.rental;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import static org.junit.jupiter.api.Assertions.*;

class RentalApplicationTest {

    @Test
    void class_has_expected_annotations() {
        // ensure SpringBootApplication and EnableJpaRepositories are present
        assertNotNull(RentalApplication.class.getAnnotation(SpringBootApplication.class));
        assertNotNull(RentalApplication.class.getAnnotation(EnableJpaRepositories.class));
    }

    @Test
    void instantiation_of_class_has_no_side_effects() {
        // cover the implicit default constructor
        assertDoesNotThrow(RentalApplication::new);
    }
}
