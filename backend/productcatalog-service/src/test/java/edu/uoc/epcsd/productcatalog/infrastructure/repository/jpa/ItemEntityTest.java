package edu.uoc.epcsd.productcatalog.infrastructure.repository.jpa;

import edu.uoc.epcsd.productcatalog.domain.Item;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ItemEntityTest {

    @Test
    void fromDomain_withNull_returnsNull() {
        assertNull(ItemEntity.fromDomain(null));
    }

    @Test
    void fromDomain_withItem_populatesFieldsAndStatusMapping() {
        // create a domain Item with known values
        Item domainItem = Item.builder()
                .serialNumber("SN-123")
                .status(edu.uoc.epcsd.productcatalog.domain.ItemStatus.OPERATIONAL)
                .build();

        ItemEntity entity = ItemEntity.fromDomain(domainItem);

        assertNotNull(entity);
        assertEquals("SN-123", entity.getSerialNumber());

        // expected JPA status is obtained through the JPA enum mapping helper
        edu.uoc.epcsd.productcatalog.infrastructure.repository.jpa.ItemStatus expectedJpaStatus =
                edu.uoc.epcsd.productcatalog.infrastructure.repository.jpa.ItemStatus.fromDomain(
                        domainItem.getStatus()
                );
        assertEquals(expectedJpaStatus, entity.getStatus());
    }

    @Test
    void toDomain_populatesDomainItemIncludingProductIdAndStatusMapping() {
        // prepare a ProductEntity with an id
        ProductEntity product = new ProductEntity();
        product.setId(77L);

        // prepare a JPA ItemEntity with JPA status and product set
        ItemEntity entity = ItemEntity.builder()
                .serialNumber("SN-XYZ")
                .status(edu.uoc.epcsd.productcatalog.infrastructure.repository.jpa.ItemStatus.OPERATIONAL)
                .product(product)
                .build();

        edu.uoc.epcsd.productcatalog.domain.Item domain = entity.toDomain();

        assertNotNull(domain);
        assertEquals("SN-XYZ", domain.getSerialNumber());
        assertEquals(Long.valueOf(77L), domain.getProductId());

        // expected domain status is obtained through the JPA enum mapping helper
        edu.uoc.epcsd.productcatalog.domain.ItemStatus expectedDomainStatus =
                edu.uoc.epcsd.productcatalog.infrastructure.repository.jpa.ItemStatus.toDomain(entity.getStatus());
        assertEquals(expectedDomainStatus, domain.getStatus());
    }

    @Test
    void toDomain_whenProductIsNull_throwsNullPointerException() {
        ItemEntity entity = ItemEntity.builder()
                .serialNumber("SN-NOP")
                .status(edu.uoc.epcsd.productcatalog.infrastructure.repository.jpa.ItemStatus.OPERATIONAL)
                .product(null)
                .build();

        assertThrows(NullPointerException.class, entity::toDomain);
    }
}
