package com.ecommercesystem.orderservice.service;

import com.ecommercesystem.orderservice.dto.InventoryUpdateResponse;
import com.ecommercesystem.orderservice.dto.OrderRequest;
import com.ecommercesystem.orderservice.dto.OrderResponse;
import com.ecommercesystem.orderservice.model.Order;
import com.ecommercesystem.orderservice.model.OrderStatus;
import com.ecommercesystem.orderservice.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceUnitTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        // Set the inventory service URL
        ReflectionTestUtils.setField(orderService, "inventoryServiceUrl", "http://localhost:8082");
    }

    @Test
    void placeOrder_shouldCreateOrderSuccessfully() {
        OrderRequest request = new OrderRequest();
        request.setProductId(1001L);
        request.setQuantity(5);

        // Mock the inventory service response
        InventoryUpdateResponse inventoryResponse = new InventoryUpdateResponse();
        inventoryResponse.setProductId(1001L);
        inventoryResponse.setProductName("Laptop");
        inventoryResponse.setQuantityDeducted(5);
        inventoryResponse.setUpdatedBatchIds(List.of(1));
        inventoryResponse.setMessage("Inventory updated successfully.");

        when(restTemplate.postForObject(
                "http://localhost:8082/inventory/update",
                any(),
                eq(InventoryUpdateResponse.class)
        )).thenReturn(inventoryResponse);

        // Mock saving the order
        Order savedOrder = new Order();
        savedOrder.setOrderId(1L);
        savedOrder.setProductId(1001L);
        savedOrder.setProductName("Laptop");
        savedOrder.setQuantity(5);
        savedOrder.setStatus(OrderStatus.PLACED);
        savedOrder.setOrderDate(LocalDate.now());

        when(orderRepository.save(any(Order.class)))
                .thenReturn(savedOrder);

        OrderResponse response = orderService.placeOrder(request);

        assertNotNull(response);
        assertEquals(1L, response.getOrderId());
        assertEquals(1001L, response.getProductId());
        assertEquals("Laptop", response.getProductName());
        assertEquals(5, response.getQuantity());
        assertEquals("PLACED", response.getStatus());
        assertTrue(response.getMessage().contains("Order placed"));
        assertEquals(List.of(1), response.getReservedFromBatchIds());
    }

    @Test
    void placeOrder_shouldSaveOrderWithCorrectDetails() {
        OrderRequest request = new OrderRequest();
        request.setProductId(1002L);
        request.setQuantity(3);

        InventoryUpdateResponse inventoryResponse = new InventoryUpdateResponse();
        inventoryResponse.setProductId(1002L);
        inventoryResponse.setProductName("Smartphone");
        inventoryResponse.setQuantityDeducted(3);
        inventoryResponse.setUpdatedBatchIds(List.of(9));
        inventoryResponse.setMessage("Inventory updated successfully.");

        when(restTemplate.postForObject(
                anyString(),
                any(),
                eq(InventoryUpdateResponse.class)
        )).thenReturn(inventoryResponse);

        Order savedOrder = new Order();
        savedOrder.setOrderId(2L);
        savedOrder.setProductId(1002L);
        savedOrder.setProductName("Smartphone");
        savedOrder.setQuantity(3);
        savedOrder.setStatus(OrderStatus.PLACED);
        savedOrder.setOrderDate(LocalDate.now());

        when(orderRepository.save(any(Order.class)))
                .thenReturn(savedOrder);

        orderService.placeOrder(request);

        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository, times(1)).save(orderCaptor.capture());

        Order savedOrderArg = orderCaptor.getValue();
        assertEquals(1002L, savedOrderArg.getProductId());
        assertEquals("Smartphone", savedOrderArg.getProductName());
        assertEquals(3, savedOrderArg.getQuantity());
        assertEquals(OrderStatus.PLACED, savedOrderArg.getStatus());
        assertNotNull(savedOrderArg.getOrderDate());
    }

    @Test
    void placeOrder_shouldCallInventoryService() {
        OrderRequest request = new OrderRequest();
        request.setProductId(1003L);
        request.setQuantity(2);

        InventoryUpdateResponse inventoryResponse = new InventoryUpdateResponse();
        inventoryResponse.setProductId(1003L);
        inventoryResponse.setProductName("Tablet");
        inventoryResponse.setQuantityDeducted(2);
        inventoryResponse.setUpdatedBatchIds(new ArrayList<>());

        when(restTemplate.postForObject(
                anyString(),
                any(),
                eq(InventoryUpdateResponse.class)
        )).thenReturn(inventoryResponse);

        Order savedOrder = new Order();
        savedOrder.setOrderId(3L);
        savedOrder.setProductId(1003L);
        savedOrder.setProductName("Tablet");
        savedOrder.setQuantity(2);
        savedOrder.setStatus(OrderStatus.PLACED);

        when(orderRepository.save(any(Order.class)))
                .thenReturn(savedOrder);

        orderService.placeOrder(request);

        verify(restTemplate, times(1)).postForObject(
                contains("/inventory/update"),
                any(),
                eq(InventoryUpdateResponse.class)
        );
    }

    @Test
    void placeOrder_shouldReturnOrderWithBatchIds() {
        OrderRequest request = new OrderRequest();
        request.setProductId(1005L);
        request.setQuantity(10);

        InventoryUpdateResponse inventoryResponse = new InventoryUpdateResponse();
        inventoryResponse.setProductId(1005L);
        inventoryResponse.setProductName("Smartwatch");
        inventoryResponse.setQuantityDeducted(10);
        inventoryResponse.setUpdatedBatchIds(List.of(2, 5, 7));

        when(restTemplate.postForObject(
                anyString(),
                any(),
                eq(InventoryUpdateResponse.class)
        )).thenReturn(inventoryResponse);

        Order savedOrder = new Order();
        savedOrder.setOrderId(4L);
        savedOrder.setProductId(1005L);
        savedOrder.setProductName("Smartwatch");
        savedOrder.setQuantity(10);
        savedOrder.setStatus(OrderStatus.PLACED);

        when(orderRepository.save(any(Order.class)))
                .thenReturn(savedOrder);

        OrderResponse response = orderService.placeOrder(request);

        assertNotNull(response.getReservedFromBatchIds());
        assertEquals(3, response.getReservedFromBatchIds().size());
        assertTrue(response.getReservedFromBatchIds().contains(2));
        assertTrue(response.getReservedFromBatchIds().contains(5));
        assertTrue(response.getReservedFromBatchIds().contains(7));
    }
}

