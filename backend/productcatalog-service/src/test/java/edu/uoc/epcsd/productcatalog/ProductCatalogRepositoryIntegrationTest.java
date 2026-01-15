package edu.uoc.epcsd.productcatalog;

import edu.uoc.epcsd.productcatalog.domain.Category;
import edu.uoc.epcsd.productcatalog.domain.Product;
import edu.uoc.epcsd.productcatalog.domain.repository.ProductRepository;
import edu.uoc.epcsd.productcatalog.infrastructure.repository.jpa.CategoryEntity;
import edu.uoc.epcsd.productcatalog.infrastructure.repository.jpa.ProductEntity;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

@DataJpaTest
@AutoConfigureTestDatabase(replace= AutoConfigureTestDatabase.Replace.NONE)
@ComponentScan(basePackages = "edu.uoc.epcsd.productcatalog.infrastructure.repository.jpa")
@ActiveProfiles("test")
class ProductCatalogRepositoryIntegrationTest {
    private int initialSize;

    private List<Product> expectedProducts;

    @Autowired
    private TestEntityManager testEntityManager;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void setUp() {
        // Get the initial size of products in the repository
        initialSize = productRepository.findAllProducts().size();

        // Create a product category
        Category category = Category.builder()
                .id(1L)
                .name("Cámaras de fotos")
                .description("Cámaras fotográficas con flash y memoria interna")
                .parentId(null)
                .build();

        // Convert the category to entity
        CategoryEntity categoryEntity = CategoryEntity.fromDomain(category);

        // Persist the category entity
        testEntityManager.persistAndFlush(categoryEntity);

        // Create a product
        Product product1 = Product.builder()
                .name("Cámara de fotos Canon CA-25")
                .description("Cámara con 300 megapíxeles y enfoque profesional")
                .dailyPrice(20.5)
                .brand("Canon")
                .model("CA-25")
                .build();

        // Convert the product to entity
        ProductEntity productEntity1 = ProductEntity.fromDomain(product1);

        // Associate the product to the category
        productEntity1.setCategory(categoryEntity);

        // Persist the product entity
        testEntityManager.persistAndFlush(productEntity1);

        // Convert the product entity to domain object
        product1 = productEntity1.toDomain();

        // Create another product for the category
        Product product2 = Product.builder()
                .name("Cámara de fotos 2")
                .description("Descripción cámara 2")
                .dailyPrice(15.0)
                .brand("Nikon")
                .model("N-200")
                .build();

        // Convert the product to entity
        ProductEntity productEntity2 = ProductEntity.fromDomain(product2);

        // Associate the product to the category
        productEntity2.setCategory(categoryEntity);

        // Persist the product entity
        testEntityManager.persistAndFlush(productEntity2);

        // Convert the product entity to domain object
        product2 = productEntity2.toDomain();

        // Prepare the expected products list
        expectedProducts = List.of(product1, product2);
    }

    @Test
    void findAllProducts() {
        // Fetch products from the repository
        List<Product> productsFromDatabase = productRepository.findAllProducts();

        // Assert that the fetched products match the expected products
        Assertions.assertEquals(initialSize + 2, productsFromDatabase.size());

        for (int i = initialSize; i < expectedProducts.size(); i++) {
            Product expectedProduct = expectedProducts.get(i);
            Product actualProduct = productsFromDatabase.get(i);

            Assertions.assertEquals(expectedProduct.getName(), actualProduct.getName());
            Assertions.assertEquals(expectedProduct.getDescription(), actualProduct.getDescription());
            Assertions.assertEquals(expectedProduct.getDailyPrice(), actualProduct.getDailyPrice());
            Assertions.assertEquals(expectedProduct.getBrand(), actualProduct.getBrand());
            Assertions.assertEquals(expectedProduct.getModel(), actualProduct.getModel());
        }
    }
}
