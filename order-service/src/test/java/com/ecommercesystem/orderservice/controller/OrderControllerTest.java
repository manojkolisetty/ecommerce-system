package com.ecommercesystem.orderservice.controller;

import com.ecommercesystem.orderservice.dto.OrderRequest;
import com.ecommercesystem.orderservice.dto.OrderResponse;
import com.ecommercesystem.orderservice.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void placeOrder_shouldReturnOkWithOrderResponse() throws Exception {
        OrderRequest request = new OrderRequest();
        request.setProductId(1001L);
        request.setQuantity(5);

        OrderResponse response = new OrderResponse();
        response.setOrderId(1L);
        response.setProductId(1001L);
        response.setProductName("Laptop");
        response.setQuantity(5);
        response.setStatus("PLACED");
        response.setReservedFromBatchIds(List.of(1));
        response.setMessage("Order placed. Inventory reserved.");

        when(orderService.placeOrder(any(OrderRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/order")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(1L))
                .andExpect(jsonPath("$.productId").value(1001L))
                .andExpect(jsonPath("$.productName").value("Laptop"))
                .andExpect(jsonPath("$.quantity").value(5))
                .andExpect(jsonPath("$.status").value("PLACED"))
                .andExpect(jsonPath("$.message").value("Order placed. Inventory reserved."));
    }

    @Test
    void placeOrder_shouldIncludeBatchIds() throws Exception {
        OrderRequest request = new OrderRequest();
        request.setProductId(1005L);
        request.setQuantity(10);

        OrderResponse response = new OrderResponse();
        response.setOrderId(2L);
        response.setProductId(1005L);
        response.setProductName("Smartwatch");
        response.setQuantity(10);
        response.setStatus("PLACED");
        response.setReservedFromBatchIds(List.of(2, 5, 7));
        response.setMessage("Order placed. Inventory reserved.");

        when(orderService.placeOrder(any(OrderRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/order")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservedFromBatchIds.length()").value(3))
                .andExpect(jsonPath("$.reservedFromBatchIds[0]").value(2))
                .andExpect(jsonPath("$.reservedFromBatchIds[1]").value(5))
                .andExpect(jsonPath("$.reservedFromBatchIds[2]").value(7));
    }
}

