package edu.uoc.epcsd.productcatalog.infrastructure.repository.jpa;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ItemStatusTest {

    @Test
    void fromDomain_maps_each_domain_value_to_jpa() {
        for (edu.uoc.epcsd.productcatalog.domain.ItemStatus domainStatus :
                edu.uoc.epcsd.productcatalog.domain.ItemStatus.values()) {
            ItemStatus jpaStatus = ItemStatus.fromDomain(domainStatus);
            assertNotNull(jpaStatus);
            assertEquals(domainStatus.ordinal(), jpaStatus.ordinal());
            assertEquals(domainStatus.name(), jpaStatus.name());
        }
    }

    @Test
    void toDomain_maps_each_jpa_value_to_domain() {
        for (ItemStatus jpaStatus : ItemStatus.values()) {
            edu.uoc.epcsd.productcatalog.domain.ItemStatus domainStatus = ItemStatus.toDomain(jpaStatus);
            assertNotNull(domainStatus);
            assertEquals(jpaStatus.ordinal(), domainStatus.ordinal());
            assertEquals(jpaStatus.name(), domainStatus.name());
        }
    }

    @Test
    void round_trip_domain_to_jpa_to_domain_preserves_value() {
        for (edu.uoc.epcsd.productcatalog.domain.ItemStatus domainStatus :
                edu.uoc.epcsd.productcatalog.domain.ItemStatus.values()) {
            edu.uoc.epcsd.productcatalog.domain.ItemStatus result =
                    ItemStatus.toDomain(ItemStatus.fromDomain(domainStatus));
            assertEquals(domainStatus, result);
        }
    }

    @Test
    void fromDomain_null_throws_npe() {
        assertThrows(NullPointerException.class, () -> ItemStatus.fromDomain(null));
    }

    @Test
    void toDomain_null_throws_npe() {
        assertThrows(NullPointerException.class, () -> ItemStatus.toDomain(null));
    }
}
