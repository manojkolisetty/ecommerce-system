package com.ecommercesystem.orderservice;

import com.ecommercesystem.orderservice.dto.OrderRequest;
import com.ecommercesystem.orderservice.dto.OrderResponse;
import com.ecommercesystem.orderservice.model.Order;
import com.ecommercesystem.orderservice.repository.OrderRepository;
import com.ecommercesystem.orderservice.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OrderIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private OrderRepository orderRepository;

    @BeforeEach
    void setUp() {
        // Clear orders before each test
        orderRepository.deleteAll();
    }

    @Test
    void placeOrder_shouldCreateOrderSuccessfully() {
        OrderRequest request = new OrderRequest();
        request.setProductId(1001L);
        request.setQuantity(5);

        ResponseEntity<OrderResponse> response = restTemplate.postForEntity(
                "/order",
                request,
                OrderResponse.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1001L, response.getBody().getProductId());
        assertEquals(5, response.getBody().getQuantity());
        assertEquals("PLACED", response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Order placed"));
        assertNotNull(response.getBody().getReservedFromBatchIds());
        assertTrue(response.getBody().getReservedFromBatchIds().size() > 0);
    }

    @Test
    void placeOrder_shouldSaveOrderInDatabase() {
        OrderRequest request = new OrderRequest();
        request.setProductId(1002L);
        request.setQuantity(3);

        ResponseEntity<OrderResponse> response = restTemplate.postForEntity(
                "/order",
                request,
                OrderResponse.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());

        // Verify order was saved in database
        long orderId = response.getBody().getOrderId();
        Order savedOrder = orderRepository.findById(orderId).orElse(null);

        assertNotNull(savedOrder);
        assertEquals(1002L, savedOrder.getProductId());
        assertEquals(3, savedOrder.getQuantity());
        assertEquals("PLACED", savedOrder.getStatus().toString());
    }

    @Test
    void placeOrder_shouldReturnOrderId() {
        OrderRequest request = new OrderRequest();
        request.setProductId(1003L);
        request.setQuantity(2);

        ResponseEntity<OrderResponse> response = restTemplate.postForEntity(
                "/order",
                request,
                OrderResponse.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().getOrderId() > 0);
    }

    @Test
    void placeOrder_shouldIncludeProductNameInResponse() {
        OrderRequest request = new OrderRequest();
        request.setProductId(1001L);
        request.setQuantity(1);

        ResponseEntity<OrderResponse> response = restTemplate.postForEntity(
                "/order",
                request,
                OrderResponse.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody().getProductName());
        assertEquals("Laptop", response.getBody().getProductName());
    }

    @Test
    void placeOrder_shouldReturnBatchIdsUsed() {
        OrderRequest request = new OrderRequest();
        request.setProductId(1005L);  // Smartwatch with multiple batches
        request.setQuantity(10);

        ResponseEntity<OrderResponse> response = restTemplate.postForEntity(
                "/order",
                request,
                OrderResponse.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody().getReservedFromBatchIds());
        assertFalse(response.getBody().getReservedFromBatchIds().isEmpty());
    }
}

