package com.guvi.projects.StockFlow.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.guvi.projects.StockFlow.dto.OrderItemRequest;
import com.guvi.projects.StockFlow.dto.OrderItemResponse;
import com.guvi.projects.StockFlow.dto.OrderRequest;
import com.guvi.projects.StockFlow.dto.OrderResponse;
import com.guvi.projects.StockFlow.entity.Order;
import com.guvi.projects.StockFlow.enums.OrderStatus;
import com.guvi.projects.StockFlow.exception.BadRequestException;
import com.guvi.projects.StockFlow.exception.GlobalExceptionHandler;
import com.guvi.projects.StockFlow.exception.ResourceNotFoundException;
import com.guvi.projects.StockFlow.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    @Mock
    private OrderService orderService;

    @InjectMocks
    private OrderController orderController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(orderController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void placeOrder_ShouldReturnOrder() throws Exception {
        // Prepare request
        OrderItemRequest item = new OrderItemRequest(1L, 2);
        OrderRequest request = new OrderRequest(List.of(item));

        // Prepare response (Order entity)
        Order order = new Order();
        order.setId(100L);
        order.setStatus(OrderStatus.CREATED);
        order.setCreatedAt(LocalDateTime.now());

        when(orderService.placeOrder(any(OrderRequest.class))).thenReturn(order);

        mockMvc.perform(post("/api/user/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(100L))
                .andExpect(jsonPath("$.status").value("CREATED"));
    }

    @Test
    void cancelOrder_ShouldReturnCancelledOrder() throws Exception {
        Long orderId = 1L;
        Order cancelledOrder = new Order();
        cancelledOrder.setId(orderId);
        cancelledOrder.setStatus(OrderStatus.CANCELLED);
        cancelledOrder.setCreatedAt(LocalDateTime.now());

        when(orderService.cancelOrder(eq(orderId))).thenReturn(cancelledOrder);

        mockMvc.perform(post("/api/user/orders/{id}/cancel", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void getOrders_ShouldReturnPageOfOrderResponses() throws Exception {
        // Prepare OrderItemResponse list
        OrderItemResponse itemResponse = new OrderItemResponse(1L, "Product Name", 2, 100.00);
        List<OrderItemResponse> items = Collections.singletonList(itemResponse);

        // Create OrderResponse using record constructor
        String createdAt = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        OrderResponse response = new OrderResponse(10L, "CONFIRMED", createdAt, items);

        List<OrderResponse> list = Collections.singletonList(response);
        Page<OrderResponse> page = new PageImpl<>(list, PageRequest.of(0, 10), 1);

        when(orderService.getOrders(anyInt(), anyInt())).thenReturn(page);

        mockMvc.perform(get("/api/user/orders")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(10L))
                .andExpect(jsonPath("$.content[0].status").value("CONFIRMED"))
                .andExpect(jsonPath("$.content[0].createdAt").value(createdAt))
                .andExpect(jsonPath("$.content[0].items.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void placeOrder_ShouldReturnBadRequestWhenInvalidData() throws Exception {
        OrderRequest invalidRequest = new OrderRequest(Collections.emptyList());
        when(orderService.placeOrder(any(OrderRequest.class)))
                .thenThrow(new BadRequestException("Order must contain at least one item"));

        mockMvc.perform(post("/api/user/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Order must contain at least one item"));
    }

    @Test
    void cancelOrder_ShouldReturnNotFoundWhenOrderDoesNotExist() throws Exception {
        Long invalidId = 999L;
        when(orderService.cancelOrder(eq(invalidId)))
                .thenThrow(new ResourceNotFoundException("Order not found with id: " + invalidId));

        mockMvc.perform(post("/api/user/orders/{id}/cancel", invalidId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Order not found with id: 999"));
    }

    @Test
    void getOrders_ShouldUseDefaultPaginationWhenParamsMissing() throws Exception {
        Page<OrderResponse> emptyPage = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
        when(orderService.getOrders(eq(0), eq(10))).thenReturn(emptyPage);

        mockMvc.perform(get("/api/user/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0))
                .andExpect(jsonPath("$.pageable.pageNumber").value(0))
                .andExpect(jsonPath("$.pageable.pageSize").value(10));
    }
}