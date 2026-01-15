package edu.uoc.epcsd.productcatalog.application.rest.request;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FindCategoriesByCriteriaTest {

    @Test
    void constructorAndGettersShouldReturnProvidedValues() {
        String name = "Electronics";
        String description = "Devices and gadgets";
        Long parentId = 5L;

        FindCategoriesByCriteria criteria = new FindCategoriesByCriteria(name, description, parentId);

        assertEquals(name, criteria.getName());
        assertEquals(description, criteria.getDescription());
        assertEquals(parentId, criteria.getParentId());
    }

    @Test
    void constructorAndGettersShouldHandleNullValues() {
        FindCategoriesByCriteria criteria = new FindCategoriesByCriteria(null, null, null);

        assertNull(criteria.getName());
        assertNull(criteria.getDescription());
        assertNull(criteria.getParentId());
    }
}
