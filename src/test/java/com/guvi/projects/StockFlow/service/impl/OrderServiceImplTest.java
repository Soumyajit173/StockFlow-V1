package com.guvi.projects.StockFlow.service.impl;

import com.guvi.projects.StockFlow.dto.OrderItemRequest;
import com.guvi.projects.StockFlow.dto.OrderRequest;
import com.guvi.projects.StockFlow.dto.OrderResponse;
import com.guvi.projects.StockFlow.entity.Order;
import com.guvi.projects.StockFlow.entity.OrderItem;
import com.guvi.projects.StockFlow.entity.Product;
import com.guvi.projects.StockFlow.entity.User;
import com.guvi.projects.StockFlow.enums.OrderStatus;
import com.guvi.projects.StockFlow.exception.BadRequestException;
import com.guvi.projects.StockFlow.exception.ResourceNotFoundException;
import com.guvi.projects.StockFlow.repository.OrderRepository;
import com.guvi.projects.StockFlow.repository.ProductRepository;
import com.guvi.projects.StockFlow.repository.UserRepository;
import com.guvi.projects.StockFlow.util.MapperUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private OrderServiceImpl orderService;

    private MockedStatic<SecurityContextHolder> securityContextHolderMock;
    private MockedStatic<MapperUtil> mapperUtilMock;

    @BeforeEach
    void setUp() {
        securityContextHolderMock = mockStatic(SecurityContextHolder.class);
        mapperUtilMock = mockStatic(MapperUtil.class);
    }

    @AfterEach
    void tearDown() {
        securityContextHolderMock.close();
        mapperUtilMock.close();
    }

    @Test
    void placeOrder_ShouldCreateOrder_WhenValidRequest() {
        String email = "user@example.com";
        OrderItemRequest itemRequest = new OrderItemRequest(1L, 2);
        OrderRequest request = new OrderRequest(List.of(itemRequest));

        User user = new User();
        user.setId(1L);
        user.setEmail(email);

        Product product = new Product();
        product.setId(1L);
        product.setPrice(100.0);
        product.setStock(10);

        Order savedOrder = new Order();
        savedOrder.setId(100L);
        savedOrder.setStatus(OrderStatus.CREATED);
        savedOrder.setCreatedAt(LocalDateTime.now());
        savedOrder.setUser(user);

        securityContextHolderMock.when(SecurityContextHolder::getContext).thenReturn(mock(org.springframework.security.core.context.SecurityContext.class));
        when(SecurityContextHolder.getContext().getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(email);

        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        Order result = orderService.placeOrder(request);

        assertNotNull(result);
        assertEquals(100L, result.getId());
        assertEquals(8, product.getStock()); // 10 - 2 = 8
        verify(productRepository).findById(1L);
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void placeOrder_ShouldThrowResourceNotFoundException_WhenUserNotFound() {
        String email = "unknown@example.com";
        OrderRequest request = new OrderRequest(List.of(new OrderItemRequest(1L, 1)));

        securityContextHolderMock.when(SecurityContextHolder::getContext).thenReturn(mock(org.springframework.security.core.context.SecurityContext.class));
        when(SecurityContextHolder.getContext().getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(email);
        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> orderService.placeOrder(request));
        verify(productRepository, never()).findById(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void placeOrder_ShouldThrowResourceNotFoundException_WhenProductNotFound() {
        String email = "user@example.com";
        OrderRequest request = new OrderRequest(List.of(new OrderItemRequest(999L, 1)));

        User user = new User();
        user.setEmail(email);

        securityContextHolderMock.when(SecurityContextHolder::getContext).thenReturn(mock(org.springframework.security.core.context.SecurityContext.class));
        when(SecurityContextHolder.getContext().getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(email);
        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(user));
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> orderService.placeOrder(request));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void placeOrder_ShouldThrowBadRequestException_WhenInsufficientStock() {
        String email = "user@example.com";
        OrderItemRequest itemRequest = new OrderItemRequest(1L, 15); // quantity > stock
        OrderRequest request = new OrderRequest(List.of(itemRequest));

        User user = new User();
        user.setEmail(email);

        Product product = new Product();
        product.setId(1L);
        product.setStock(10);

        securityContextHolderMock.when(SecurityContextHolder::getContext).thenReturn(mock(org.springframework.security.core.context.SecurityContext.class));
        when(SecurityContextHolder.getContext().getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(email);
        when(userRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertThrows(BadRequestException.class, () -> orderService.placeOrder(request));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void cancelOrder_ShouldCancelAndRestoreStock_WhenOrderExistsAndNotCancelled() {
        Long orderId = 1L;
        Product product = new Product();
        product.setId(1L);
        product.setStock(5);

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(2);

        Order order = new Order();
        order.setId(orderId);
        order.setStatus(OrderStatus.CREATED);
        order.setItems(List.of(item));

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        Order result = orderService.cancelOrder(orderId);

        assertEquals(OrderStatus.CANCELLED, result.getStatus());
        assertEquals(7, product.getStock()); // Stock restored: 5 + 2 = 7
        verify(orderRepository).findById(orderId);
    }

    @Test
    void cancelOrder_ShouldThrowResourceNotFoundException_WhenOrderNotFound() {
        Long orderId = 999L;
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> orderService.cancelOrder(orderId));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void cancelOrder_ShouldThrowRuntimeException_WhenAlreadyCancelled() {
        Long orderId = 1L;
        Order order = new Order();
        order.setId(orderId);
        order.setStatus(OrderStatus.CANCELLED);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        assertThrows(RuntimeException.class, () -> orderService.cancelOrder(orderId));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void getOrders_ShouldReturnPageOfOrderResponses() {
        int page = 0;
        int size = 10;
        PageRequest pageRequest = PageRequest.of(page, size);

        Order order = new Order();
        order.setId(1L);
        Page<Order> orderPage = new PageImpl<>(List.of(order), pageRequest, 1);

        OrderResponse response = new OrderResponse(1L, "CREATED", "2025-01-01T00:00:00", List.of());

        when(orderRepository.findAll(pageRequest)).thenReturn(orderPage);
        mapperUtilMock.when(() -> MapperUtil.toOrderResponse(any(Order.class))).thenReturn(response);

        Page<OrderResponse> result = orderService.getOrders(page, size);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1L, result.getContent().get(0).id());
        verify(orderRepository).findAll(pageRequest);
        mapperUtilMock.verify(() -> MapperUtil.toOrderResponse(any(Order.class)));
    }
}