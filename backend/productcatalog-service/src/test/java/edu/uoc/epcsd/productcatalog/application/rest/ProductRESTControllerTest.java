package edu.uoc.epcsd.productcatalog.application.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.uoc.epcsd.productcatalog.application.rest.request.CreateProductRequest;
import edu.uoc.epcsd.productcatalog.domain.Product;
import edu.uoc.epcsd.productcatalog.domain.service.ProductService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductRESTControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

    // ---------- UPDATE PRODUCT OK ----------
    @Test
    void updateProduct_shouldReturnOk() throws Exception {
        Mockito.when(productService.updateProduct(any(Product.class)))
                .thenReturn(100L);

        CreateProductRequest request = new CreateProductRequest("Product A", "Description updated", 10.5, "BrandA", "M1", 1L);

        mockMvc.perform(post("/products/100")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("100"));
    }

    // ---------- CREATE PRODUCT CATEGORY NOT FOUND ----------
    @Test
    void createProduct_shouldReturnCategoryNotFound() throws Exception {
        Mockito.when(productService.createProduct(any(Product.class)))
                .thenThrow(new IllegalArgumentException("category not found"));

        CreateProductRequest request = new CreateProductRequest("Product B", "Description B", 15.0, "BrandB", "M2", 999L);
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    // ---------- UPDATE PRODUCT BAD REQUEST ----------
    @Test
    void updateProduct_shouldReturnNotFound() throws Exception {
        Mockito.when(productService.updateProduct(any(Product.class)))
                .thenThrow(new IllegalArgumentException("invalid id"));

        CreateProductRequest request = new CreateProductRequest("Product A", "Description updated", 10.5, "BrandA", "M1", 1L);
        mockMvc.perform(post("/products/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    // ---------- DELETE PRODUCT OK ----------
    @Test
    void removeProduct_shouldReturnOk() throws Exception {
        mockMvc.perform(delete("/products/5"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    // ---------- DELETE PRODUCT BAD REQUEST ----------
    @Test
    void removeProduct_shouldReturnNotFound() throws Exception {
        Mockito.doThrow(new IllegalArgumentException("not found"))
                .when(productService).deleteProduct(50L);

        mockMvc.perform(delete("/products/50"))
                .andExpect(status().isNotFound());
    }

    // ---------- GET PRODUCT BY ID OK ----------
    @Test
    void findProductById_shouldReturnOk() throws Exception {
        Product product = Product.builder()
                .id(99L)
                .name("Product A")
                .description("Description A")
                .dailyPrice(10.0)
                .brand("BrandA")
                .model("M1")
                .categoryId(2L)
                .build();
        Mockito.when(productService.findProductById(99L))
                .thenReturn(java.util.Optional.of(product));
        mockMvc.perform(get("/products/99"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(99L))
                .andExpect(jsonPath("$.name").value("Product A"))
                .andExpect(jsonPath("$.description").value("Description A"))
                .andExpect(jsonPath("$.dailyPrice").value(10.0))
                .andExpect(jsonPath("$.brand").value("BrandA"))
                .andExpect(jsonPath("$.model").value("M1"))
                .andExpect(jsonPath("$.categoryId").value(2L));
    }

    // ---------- GET PRODUCT BY ID NOT FOUND ----------
    @Test
    void findProductById_shouldReturnNotFound() throws Exception {
        Mockito.when(productService.findProductById(100L))
                .thenReturn(java.util.Optional.empty());
        mockMvc.perform(get("/products/100"))
                .andExpect(status().isNotFound());
    }

    // ---------- GET PRODUCT ITEMS OK ----------
    @Test
    void findProductItems_shouldReturnOk() throws Exception {
        mockMvc.perform(get("/products/1/items"))
                .andExpect(status().isOk());
    }

    // ---------- GET PRODUCT ITEMS BAD REQUEST ----------
    @Test
    void findProductItems_shouldReturnNotFound() throws Exception {
        Mockito.when(productService.findProductItems(200L))
                .thenThrow(new IllegalArgumentException("not found"));
        mockMvc.perform(get("/products/200/items"))
                .andExpect(status().isNotFound());
    }

    // ---------- FIND PRODUCTS BY CRITERIA OK ----------
    @Test
    void findProductsByCriteria_shouldReturnOk() throws Exception {
        mockMvc.perform(get("/products/search")
                        .param("name", "Product A")
                        .param("categoryId", "2"))
                .andExpect(status().isOk());
    }

    // ---------- FIND PRODUCTS BY CRITERIA BAD REQUEST ----------
    @Test
    void findProductsByCriteria_shouldReturnNotFound() throws Exception {
        Mockito.when(productService.findProductsByExample(any(Product.class)))
                .thenThrow(new IllegalArgumentException("invalid category"));
        mockMvc.perform(get("/products/search")
                        .param("name", "Product A")
                        .param("categoryId", "999"))
                .andExpect(status().isNotFound());
    }

    // ---------- GET ALL PRODUCTS ----------
    @Test
    void getAllProducts_shouldReturnList() throws Exception {
        Product p1 = Product.builder().id(1L).name("Prod1").description("d").dailyPrice(1.0).brand("B").model("M").categoryId(1L).build();
        Product p2 = Product.builder().id(2L).name("Prod2").description("d2").dailyPrice(2.0).brand("B2").model("M2").categoryId(1L).build();

        Mockito.when(productService.findAllProducts()).thenReturn(Arrays.asList(p1, p2));

        mockMvc.perform(get("/products")).andExpect(status().isOk()).andExpect(content().string(containsString("Prod1"))).andExpect(content().string(containsString("Prod2")));
    }

    // ---------- CREATE PRODUCT OK ----------
    @Test
    void createProduct_shouldReturnCreated() throws Exception {
        Mockito.when(productService.createProduct(any(Product.class))).thenReturn(123L);

        CreateProductRequest request = new CreateProductRequest("NewProduct", "NewDesc", 3.5, "BrandX", "MX", 2L);

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().string("123"));
    }
}
