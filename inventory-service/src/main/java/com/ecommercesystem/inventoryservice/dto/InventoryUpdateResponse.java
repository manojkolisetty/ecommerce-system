package com.ecommercesystem.inventoryservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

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

