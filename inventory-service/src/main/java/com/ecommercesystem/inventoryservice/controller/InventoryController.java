package com.ecommercesystem.inventoryservice.controller;

import com.ecommercesystem.inventoryservice.dto.InventoryResponse;
import com.ecommercesystem.inventoryservice.dto.InventoryUpdateRequest;
import com.ecommercesystem.inventoryservice.dto.InventoryUpdateResponse;
import com.ecommercesystem.inventoryservice.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventory")
@Tag(name = "Inventory", description = "Inventory management APIs")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    @GetMapping("/{productId}")
    @Operation(summary = "Get inventory by product ID", description = "Returns inventory batches sorted by expiry date for a given product")
    public ResponseEntity<InventoryResponse> getInventoryByProductId(
            @Parameter(description = "Product ID") @PathVariable long productId) {
        InventoryResponse response = inventoryService.getInventoryByProductId(productId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/update")
    @Operation(summary = "Update inventory", description = "Deducts inventory quantity after an order is placed (FEFO strategy)")
    public ResponseEntity<InventoryUpdateResponse> updateInventory(@RequestBody InventoryUpdateRequest request) {
        InventoryUpdateResponse response = inventoryService.updateInventory(request);
        return ResponseEntity.ok(response);
    }
}
