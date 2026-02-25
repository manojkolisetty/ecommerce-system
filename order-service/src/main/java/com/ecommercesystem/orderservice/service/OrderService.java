package com.ecommercesystem.orderservice.service;

import com.ecommercesystem.orderservice.dto.InventoryUpdateResponse;
import com.ecommercesystem.orderservice.dto.OrderRequest;
import com.ecommercesystem.orderservice.dto.OrderResponse;
import com.ecommercesystem.orderservice.model.Order;
import com.ecommercesystem.orderservice.model.OrderStatus;
import com.ecommercesystem.orderservice.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${inventory.service.url}")
    private String inventoryServiceUrl;

    public OrderResponse placeOrder(OrderRequest request) {

        // Step 1: Build the request body to send to Inventory Service
        Map<String, Object> inventoryRequest = new HashMap<>();
        inventoryRequest.put("productId", request.getProductId());
        inventoryRequest.put("quantity", request.getQuantity());

        // Step 2: Call Inventory Service to deduct stock
        // RestTemplate sends POST to http://localhost:8082/inventory/update
        InventoryUpdateResponse inventoryResponse = restTemplate.postForObject(
                inventoryServiceUrl + "/inventory/update",
                inventoryRequest,
                InventoryUpdateResponse.class
        );

        // Step 3: Save the order in our own H2 database
        Order order = new Order();
        order.setProductId(request.getProductId());
        order.setProductName(inventoryResponse.getProductName());
        order.setQuantity(request.getQuantity());
        order.setStatus(OrderStatus.PLACED);
        order.setOrderDate(LocalDate.now());

        Order savedOrder = orderRepository.save(order);

        // Step 4: Build and return response
        OrderResponse response = new OrderResponse();
        response.setOrderId(savedOrder.getOrderId());
        response.setProductId(request.getProductId());
        response.setProductName(inventoryResponse.getProductName());
        response.setQuantity(request.getQuantity());
        response.setStatus("PLACED");
        response.setReservedFromBatchIds(inventoryResponse.getUpdatedBatchIds());
        response.setMessage("Order placed. Inventory reserved.");

        return response;
    }
}
