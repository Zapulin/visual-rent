package edu.uoc.epcsd.productcatalog;

import edu.uoc.epcsd.productcatalog.application.rest.request.CreateCategoryRequest;
import edu.uoc.epcsd.productcatalog.application.rest.request.CreateProductRequest;
import edu.uoc.epcsd.productcatalog.domain.Product;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles("test")
class ProductCatalogRESTControllerIntegrationTest {
    private int initialSize;

    private List<Product> expectedProducts;
    HttpHeaders headers;

    @Autowired
    private TestRestTemplate restTemplate;

    @BeforeEach
    void setup() {
        headers = new HttpHeaders();
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);

        // Get the initial size of products in the repository
        ResponseEntity<Product[]> initialProductsResponse = restTemplate.getForEntity("/products", Product[].class);
        initialSize = initialProductsResponse.getBody() != null ? initialProductsResponse.getBody().length : 0;

        // Create a product category
        CreateCategoryRequest createCategoryRequestBody = new CreateCategoryRequest(null, "Cámaras de fotos", "Cámaras fotográficas con flash y memoria interna");
        Long categoryId = restTemplate.postForEntity("/categories", createCategoryRequestBody, Long.class).getBody();

        // Create 2 products under the created category
        CreateProductRequest createProductRequestBody1 = new CreateProductRequest("Cámara de fotos Canon CA-25", "Cámara con 300 megapíxeles y enfoque profesional", 20.5, "Canon", "CA-25", categoryId);
        Long productId1 = restTemplate.postForEntity("/products", createProductRequestBody1, Long.class).getBody();

        CreateProductRequest createProductRequestBody2 = new CreateProductRequest("Cámara de fotos Nikon NI-90", "Cámara con 500 megapíxeles y zoom 50x", 25.0, "Nikon", "NI-90", categoryId);
        Long productId2 = restTemplate.postForEntity("/products", createProductRequestBody2, Long.class).getBody();

        // Store the created products for later verification
        Product product1 = Product.builder()
                .id(productId1)
                .name("Cámara de fotos Canon CA-25")
                .description("Cámara con 300 megapíxeles y enfoque profesional")
                .dailyPrice(20.5)
                .brand("Canon")
                .model("CA-25")
                .categoryId(categoryId)
                .build();
        Product product2 = Product.builder()
                .id(productId2)
                .name("Cámara de fotos Nikon NI-90")
                .description("Cámara con 500 megapíxeles y zoom 50x")
                .dailyPrice(25.0)
                .brand("Nikon")
                .model("NI-90")
                .categoryId(categoryId)
                .build();
        expectedProducts = List.of(product1, product2);
    }

    @Test
    void testGetAllProducts() {
        // Do a HTTP GET request to retrieve all products
        ResponseEntity<Product[]> productResponse = restTemplate.getForEntity("/products", Product[].class);
        Product[] productsFromRestController = productResponse.getBody();

        // Assert that the retrieved products match the expected products
        Assertions.assertNotNull(productsFromRestController);
        Assertions.assertEquals(initialSize + expectedProducts.size(), productsFromRestController.length);

        // Check that each item in the expected products list is present in the retrieved products
        for (int i = initialSize; i < expectedProducts.size(); i++) {
            Product fetchedProduct = productsFromRestController[i];
            Product expectedProduct = expectedProducts.get(i);

            Assertions.assertEquals(expectedProduct.getId(), fetchedProduct.getId());
            Assertions.assertEquals(expectedProduct.getName(), fetchedProduct.getName());
            Assertions.assertEquals(expectedProduct.getDescription(), fetchedProduct.getDescription());
            Assertions.assertEquals(expectedProduct.getDailyPrice(), fetchedProduct.getDailyPrice());
            Assertions.assertEquals(expectedProduct.getBrand(), fetchedProduct.getBrand());
            Assertions.assertEquals(expectedProduct.getModel(), fetchedProduct.getModel());
            Assertions.assertEquals(expectedProduct.getCategoryId(), fetchedProduct.getCategoryId());
        }
    }
}
