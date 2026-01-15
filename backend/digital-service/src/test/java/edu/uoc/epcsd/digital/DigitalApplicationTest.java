package edu.uoc.epcsd.digital;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import static org.junit.jupiter.api.Assertions.*;

class DigitalApplicationTest {

    @Test
    void class_has_expected_annotations() {
        // ensure SpringBootApplication is present
        assertNotNull(DigitalApplication.class.getAnnotation(SpringBootApplication.class));
    }

    @Test
    void instantiation_of_class_has_no_side_effects() {
        // cover the implicit default constructor
        assertDoesNotThrow(DigitalApplication::new);
    }
}
