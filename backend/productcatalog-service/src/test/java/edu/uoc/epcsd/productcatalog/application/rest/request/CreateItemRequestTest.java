package edu.uoc.epcsd.productcatalog.application.rest.request;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CreateItemRequestTest {

    @Test
    void constructorAndGettersShouldReturnProvidedValues() {
        Long productId = 42L;
        String serialNumber = "SN-001-XYZ";

        CreateItemRequest request = new CreateItemRequest(productId, serialNumber);

        assertEquals(productId, request.getProductId());
        assertEquals(serialNumber, request.getSerialNumber());
    }

    @Test
    void constructorAndGettersShouldWorkWithEdgeValues() {
        Long productId = 0L;
        String serialNumber = "";

        CreateItemRequest request = new CreateItemRequest(productId, serialNumber);

        assertEquals(productId, request.getProductId());
        assertEquals(serialNumber, request.getSerialNumber());
    }
}
