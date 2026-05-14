package com.guvi.projects.StockFlow.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.guvi.projects.StockFlow.dto.ProductRequest;
import com.guvi.projects.StockFlow.dto.ProductResponse;
import com.guvi.projects.StockFlow.enums.ProductStatus;
import com.guvi.projects.StockFlow.exception.BadRequestException;
import com.guvi.projects.StockFlow.exception.GlobalExceptionHandler;
import com.guvi.projects.StockFlow.exception.ResourceNotFoundException;
import com.guvi.projects.StockFlow.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(productController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void create_ShouldReturnProductResponse() throws Exception {
        // Prepare request using record constructor
        ProductRequest request = new ProductRequest(
                "Laptop",
                "High performance laptop",
                1200.0,
                10,
                "ACTIVE",
                List.of(1L, 2L)
        );

        // Prepare response using record constructor
        ProductResponse response = new ProductResponse(
                100L,
                "Laptop",
                "High performance laptop",
                1200.0,
                10,
                "ACTIVE",
                List.of("Electronics", "Computers")
        );

        when(productService.create(any(ProductRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/admin/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(100L))
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.description").value("High performance laptop"))
                .andExpect(jsonPath("$.price").value(1200.0))
                .andExpect(jsonPath("$.stock").value(10))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.categories.length()").value(2));
    }

    @Test
    void getProducts_ShouldReturnPageOfProducts() throws Exception {
        ProductResponse response = new ProductResponse(
                1L,
                "Mouse",
                "Wireless mouse",
                25.0,
                50,
                "ACTIVE",
                List.of("Electronics")
        );

        List<ProductResponse> list = Collections.singletonList(response);
        Page<ProductResponse> page = new PageImpl<>(list, PageRequest.of(0, 10, Sort.by("price").ascending()), 1);

        when(productService.getProducts(any(), any(), any(), any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/admin/products")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sortBy", "price")
                        .param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.content[0].name").value("Mouse"))
                .andExpect(jsonPath("$.content[0].status").value("ACTIVE"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getProducts_ShouldApplyFilters() throws Exception {
        Page<ProductResponse> emptyPage = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10, Sort.by("price").ascending()), 0);

        when(productService.getProducts(eq("Electronics"), eq("laptop"), eq(5), any(PageRequest.class)))
                .thenReturn(emptyPage);

        mockMvc.perform(get("/api/admin/products")
                        .param("category", "Electronics")
                        .param("search", "laptop")
                        .param("lowStock", "5")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0));
    }

    @Test
    void update_ShouldReturnUpdatedProduct() throws Exception {
        Long productId = 1L;
        ProductRequest request = new ProductRequest(
                "Updated Laptop",
                "Updated description",
                1300.0,
                5,
                "INACTIVE",
                List.of(1L)
        );

        ProductResponse response = new ProductResponse(
                productId,
                "Updated Laptop",
                "Updated description",
                1300.0,
                5,
                "INACTIVE",
                List.of("Electronics")
        );

        when(productService.update(eq(productId), any(ProductRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/admin/products/{id}", productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Updated Laptop"))
                .andExpect(jsonPath("$.status").value("INACTIVE"));
    }

    @Test
    void delete_ShouldReturnOk() throws Exception {
        Long productId = 1L;
        doNothing().when(productService).delete(productId);

        mockMvc.perform(delete("/api/admin/products/{id}", productId))
                .andExpect(status().isOk());
    }

    @Test
    void create_ShouldReturnBadRequestWhenInvalidData() throws Exception {
        ProductRequest invalidRequest = new ProductRequest(
                null, null, null, null, null, null
        );

        when(productService.create(any(ProductRequest.class)))
                .thenThrow(new BadRequestException("Product name is required"));

        mockMvc.perform(post("/api/admin/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Product name is required"));
    }

    @Test
    void update_ShouldReturnNotFoundWhenProductMissing() throws Exception {
        Long invalidId = 999L;
        ProductRequest request = new ProductRequest(
                "Any", "Desc", 10.0, 1, "ACTIVE", List.of(1L)
        );

        when(productService.update(eq(invalidId), any(ProductRequest.class)))
                .thenThrow(new ResourceNotFoundException("Product not found with id: " + invalidId));

        mockMvc.perform(put("/api/admin/products/{id}", invalidId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Product not found with id: 999"));
    }

    @Test
    void delete_ShouldReturnNotFoundWhenProductMissing() throws Exception {
        Long invalidId = 999L;
        doThrow(new ResourceNotFoundException("Product not found with id: " + invalidId))
                .when(productService).delete(invalidId);

        mockMvc.perform(delete("/api/admin/products/{id}", invalidId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Product not found with id: 999"));
    }
}