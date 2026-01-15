package edu.uoc.epcsd.productcatalog.domain.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CategoryNotFoundExceptionTest {

    @Test
    void constructorShouldSetMessageIncludingId() {
        long id = 123L;
        CategoryNotFoundException ex = new CategoryNotFoundException(id);
        assertEquals("Category with id '" + id + "' not found", ex.getMessage());
    }
}
