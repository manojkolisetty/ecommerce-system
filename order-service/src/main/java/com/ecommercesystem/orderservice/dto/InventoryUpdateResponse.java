package com.ecommercesystem.orderservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

// This matches the response from Inventory Service POST /inventory/update
@Data
@AllArgsConstructor
@NoArgsConstructor
public class InventoryUpdateResponse {
    private long productId;
    private String productName;
    private long quantityDeducted;
    private List<Integer> updatedBatchIds;
    private String message;
}

