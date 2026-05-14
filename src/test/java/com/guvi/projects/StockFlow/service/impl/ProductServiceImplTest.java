package com.guvi.projects.StockFlow.service.impl;

import com.guvi.projects.StockFlow.dto.ProductRequest;
import com.guvi.projects.StockFlow.dto.ProductResponse;
import com.guvi.projects.StockFlow.entity.Category;
import com.guvi.projects.StockFlow.entity.Product;
import com.guvi.projects.StockFlow.enums.ProductStatus;
import com.guvi.projects.StockFlow.exception.ResourceNotFoundException;
import com.guvi.projects.StockFlow.repository.CategoryRepository;
import com.guvi.projects.StockFlow.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    @Test
    void create_ShouldSaveProductAndReturnResponse() {
        ProductRequest request = new ProductRequest(
                "Laptop", "High performance laptop", 1200.0, 10, "ACTIVE", List.of(1L, 2L)
        );

        Category cat1 = new Category(); cat1.setId(1L); cat1.setName("Electronics");
        Category cat2 = new Category(); cat2.setId(2L); cat2.setName("Computers");

        when(categoryRepository.findAllById(List.of(1L, 2L))).thenReturn(List.of(cat1, cat2));

        ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);
        Product savedProduct = new Product();
        savedProduct.setId(100L);
        savedProduct.setName("Laptop");
        savedProduct.setDescription("High performance laptop");
        savedProduct.setPrice(1200.0);
        savedProduct.setStock(10);
        savedProduct.setStatus(ProductStatus.ACTIVE);
        savedProduct.setCategories(List.of(cat1, cat2));

        when(productRepository.save(productCaptor.capture())).thenReturn(savedProduct);

        ProductResponse response = productService.create(request);

        assertNotNull(response);
        assertEquals(100L, response.id());
        assertEquals("Laptop", response.name());
        assertEquals(List.of("Electronics", "Computers"), response.categories());

        Product productToSave = productCaptor.getValue();
        assertEquals("Laptop", productToSave.getName());
        assertEquals(ProductStatus.ACTIVE, productToSave.getStatus());

        verify(categoryRepository).findAllById(List.of(1L, 2L));
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void update_ShouldUpdateAndReturnResponse_WhenProductExists() {
        Long productId = 1L;
        ProductRequest request = new ProductRequest(
                "Updated Laptop", "Updated description", 1300.0, 5, "INACTIVE", List.of(1L)
        );

        Category category = new Category(); category.setId(1L); category.setName("Electronics");

        Product existingProduct = new Product();
        existingProduct.setId(productId);
        existingProduct.setName("Old Laptop");
        existingProduct.setStatus(ProductStatus.ACTIVE);
        existingProduct.setCategories(List.of(category));

        when(productRepository.findById(productId)).thenReturn(Optional.of(existingProduct));

        // No need to stub categoryRepository – update() does not call it

        Product updatedProduct = new Product();
        updatedProduct.setId(productId);
        updatedProduct.setName("Updated Laptop");
        updatedProduct.setDescription("Updated description");
        updatedProduct.setPrice(1300.0);
        updatedProduct.setStock(5);
        updatedProduct.setStatus(ProductStatus.INACTIVE);
        updatedProduct.setCategories(List.of(category));

        when(productRepository.save(existingProduct)).thenReturn(updatedProduct);

        ProductResponse response = productService.update(productId, request);

        assertNotNull(response);
        assertEquals(productId, response.id());
        assertEquals("Updated Laptop", response.name());
        assertEquals("INACTIVE", response.status());

        verify(productRepository).findById(productId);
        verify(productRepository).save(existingProduct);
        verifyNoInteractions(categoryRepository); // ensure it's not called
    }

    @Test
    void update_ShouldThrowResourceNotFoundException_WhenProductNotFound() {
        Long productId = 999L;
        ProductRequest request = new ProductRequest("Any", "Desc", 10.0, 1, "ACTIVE", List.of(1L));

        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.update(productId, request));
        verify(productRepository, never()).save(any());
    }

    @Test
    void getProducts_ShouldReturnPage_WhenNoFilters() {
        Pageable pageable = PageRequest.of(0, 10);
        Product product = new Product();
        product.setId(1L);
        product.setName("Product");
        product.setStatus(ProductStatus.ACTIVE);
        product.setCategories(List.of()); // Important: avoid NPE in MapperUtil

        Page<Product> productPage = new PageImpl<>(List.of(product), pageable, 1);

        when(productRepository.findAll(pageable)).thenReturn(productPage);

        Page<ProductResponse> result = productService.getProducts(null, null, null, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(productRepository).findAll(pageable);
    }

    @Test
    void getProducts_ShouldFilterByCategory() {
        Pageable pageable = PageRequest.of(0, 10);
        String category = "Electronics";
        Page<Product> productPage = new PageImpl<>(List.of(), pageable, 0);

        when(productRepository.findByCategories_Name(category, pageable)).thenReturn(productPage);

        Page<ProductResponse> result = productService.getProducts(category, null, null, pageable);

        assertNotNull(result);
        verify(productRepository).findByCategories_Name(category, pageable);
    }

    @Test
    void getProducts_ShouldFilterBySearch() {
        Pageable pageable = PageRequest.of(0, 10);
        String search = "laptop";
        Page<Product> productPage = new PageImpl<>(List.of(), pageable, 0);

        when(productRepository.findByNameContainingIgnoreCase(search, pageable)).thenReturn(productPage);

        Page<ProductResponse> result = productService.getProducts(null, search, null, pageable);

        assertNotNull(result);
        verify(productRepository).findByNameContainingIgnoreCase(search, pageable);
    }

    @Test
    void getProducts_ShouldFilterByLowStock() {
        Pageable pageable = PageRequest.of(0, 10);
        Integer lowStock = 5;
        Page<Product> productPage = new PageImpl<>(List.of(), pageable, 0);

        when(productRepository.findByStockLessThan(lowStock, pageable)).thenReturn(productPage);

        Page<ProductResponse> result = productService.getProducts(null, null, lowStock, pageable);

        assertNotNull(result);
        verify(productRepository).findByStockLessThan(lowStock, pageable);
    }

    @Test
    void delete_ShouldCallRepositoryDeleteById() {
        Long productId = 1L;
        doNothing().when(productRepository).deleteById(productId);

        assertDoesNotThrow(() -> productService.delete(productId));
        verify(productRepository).deleteById(productId);
    }

    // Optional: test that delete does NOT throw when ID doesn't exist (implementation does not check)
    @Test
    void delete_ShouldNotThrow_WhenProductNotFound() {
        Long productId = 999L;
        doNothing().when(productRepository).deleteById(productId);

        assertDoesNotThrow(() -> productService.delete(productId));
        verify(productRepository).deleteById(productId);
    }
}