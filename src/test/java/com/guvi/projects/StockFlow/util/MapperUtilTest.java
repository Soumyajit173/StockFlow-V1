package com.guvi.projects.StockFlow.util;

import com.guvi.projects.StockFlow.dto.OrderItemResponse;
import com.guvi.projects.StockFlow.dto.OrderResponse;
import com.guvi.projects.StockFlow.dto.ProductResponse;
import com.guvi.projects.StockFlow.entity.*;
import com.guvi.projects.StockFlow.enums.OrderStatus;
import com.guvi.projects.StockFlow.enums.ProductStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MapperUtilTest {

    @Test
    void toProductResponse_ShouldMapProductWithCategories() {
        Category cat1 = new Category();
        cat1.setName("Electronics");

        Category cat2 = new Category();
        cat2.setName("Computers");

        Product product = new Product();
        product.setId(1L);
        product.setName("Laptop");
        product.setDescription("High performance");
        product.setPrice(1200.0);
        product.setStock(10);
        product.setStatus(ProductStatus.ACTIVE);
        product.setCategories(List.of(cat1, cat2));

        ProductResponse response = MapperUtil.toProductResponse(product);

        assertEquals(1L, response.id());
        assertEquals("Laptop", response.name());
        assertEquals("High performance", response.description());
        assertEquals(1200.0, response.price());
        assertEquals(10, response.stock());
        assertEquals("ACTIVE", response.status());
        assertEquals(List.of("Electronics", "Computers"), response.categories());
    }

    @Test
    void toProductResponse_ShouldHandleEmptyCategories() {
        Product product = new Product();
        product.setId(2L);
        product.setName("Mouse");
        product.setStatus(ProductStatus.INACTIVE);
        product.setCategories(List.of());

        ProductResponse response = MapperUtil.toProductResponse(product);

        assertEquals(2L, response.id());
        assertEquals("Mouse", response.name());
        assertEquals("INACTIVE", response.status());
        assertTrue(response.categories().isEmpty());
    }

    @Test
    void toOrderResponse_ShouldMapOrderWithItems() {
        Product product = new Product();
        product.setId(10L);
        product.setName("Laptop");
        product.setPrice(1200.0);

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(2);
        item.setPrice(1200.0);

        Order order = new Order();
        order.setId(100L);
        order.setStatus(OrderStatus.CONFIRMED);
        order.setCreatedAt(LocalDateTime.of(2025, 1, 15, 10, 30));
        order.setItems(List.of(item));

        OrderResponse response = MapperUtil.toOrderResponse(order);

        assertEquals(100L, response.id());
        assertEquals("CONFIRMED", response.status());
        assertEquals("2025-01-15T10:30", response.createdAt());
        List<OrderItemResponse> items = response.items();
        assertEquals(1, items.size());
        assertEquals(10L, items.get(0).productId());
        assertEquals("Laptop", items.get(0).productName());
        assertEquals(2, items.get(0).quantity());
        assertEquals(1200.0, items.get(0).price());
    }

    @Test
    void toOrderResponse_ShouldHandleEmptyItems() {
        Order order = new Order();
        order.setId(200L);
        order.setStatus(OrderStatus.CREATED);
        order.setCreatedAt(LocalDateTime.now());
        order.setItems(List.of());

        OrderResponse response = MapperUtil.toOrderResponse(order);

        assertEquals(200L, response.id());
        assertEquals("CREATED", response.status());
        assertNotNull(response.createdAt());
        assertTrue(response.items().isEmpty());
    }
}