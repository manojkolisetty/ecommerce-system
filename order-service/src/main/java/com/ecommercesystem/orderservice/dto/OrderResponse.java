package com.ecommercesystem.orderservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponse {
    private long orderId;
    private long productId;
    private String productName;
    private int quantity;
    private String status;
    private List<Integer> reservedFromBatchIds;
    private String message;
}

