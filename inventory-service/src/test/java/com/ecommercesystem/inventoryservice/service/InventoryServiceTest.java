package com.ecommercesystem.inventoryservice.service;

import com.ecommercesystem.inventoryservice.dto.InventoryResponse;
import com.ecommercesystem.inventoryservice.dto.InventoryUpdateRequest;
import com.ecommercesystem.inventoryservice.dto.InventoryUpdateResponse;
import com.ecommercesystem.inventoryservice.exception.InsufficientInventoryException;
import com.ecommercesystem.inventoryservice.exception.ProductNotFoundException;
import com.ecommercesystem.inventoryservice.factory.DefaultInventoryHandler;
import com.ecommercesystem.inventoryservice.factory.InventoryHandlerFactory;
import com.ecommercesystem.inventoryservice.model.Product;
import com.ecommercesystem.inventoryservice.model.ProductType;
import com.ecommercesystem.inventoryservice.repository.InventoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private InventoryHandlerFactory inventoryHandlerFactory;

    @InjectMocks
    private InventoryService inventoryService;

    @Test
    void getInventoryByProductId_shouldReturnBatchesSortedByExpiry() {
        Product batch1 = new Product(1, 1001, "Laptop", 50, LocalDate.of(2026, 6, 25), ProductType.DEFAULT);
        Product batch2 = new Product(2, 1001, "Laptop", 30, LocalDate.of(2026, 12, 31), ProductType.DEFAULT);
        List<Product> batches = Arrays.asList(batch1, batch2);

        when(inventoryRepository.findByProductIdOrderByExpiryDateAsc(1001)).thenReturn(batches);

        InventoryResponse response = inventoryService.getInventoryByProductId(1001);

        assertEquals(1001, response.getProductId());
        assertEquals("Laptop", response.getProductName());
        assertEquals(2, response.getBatches().size());
        assertEquals(1, response.getBatches().get(0).getBatchId());
        assertEquals(2, response.getBatches().get(1).getBatchId());
    }

    @Test
    void getInventoryByProductId_shouldThrowWhenProductNotFound() {
        when(inventoryRepository.findByProductIdOrderByExpiryDateAsc(9999)).thenReturn(Collections.emptyList());

        assertThrows(ProductNotFoundException.class, () -> {
            inventoryService.getInventoryByProductId(9999);
        });
    }

    @Test
    void updateInventory_shouldDeductAndReturnUpdatedBatches() {
        Product batch1 = new Product(1, 1001, "Laptop", 50, LocalDate.of(2026, 6, 25), ProductType.DEFAULT);
        List<Product> batches = new ArrayList<>();
        batches.add(batch1);

        when(inventoryRepository.findByProductIdOrderByExpiryDateAsc(1001)).thenReturn(batches);

        DefaultInventoryHandler handler = new DefaultInventoryHandler();
        when(inventoryHandlerFactory.getHandler(ProductType.DEFAULT)).thenReturn(handler);

        InventoryUpdateRequest request = new InventoryUpdateRequest();
        request.setProductId(1001);
        request.setQuantity(10);

        InventoryUpdateResponse response = inventoryService.updateInventory(request);

        assertEquals(1001, response.getProductId());
        assertEquals(10, response.getQuantityDeducted());
        assertEquals(1, response.getUpdatedBatchIds().size());
        assertEquals("Inventory updated successfully.", response.getMessage());
        // batch quantity should now be 40
        assertEquals(40, batch1.getQuantity());
    }

    @Test
    void updateInventory_shouldThrowWhenInsufficientStock() {
        Product batch1 = new Product(1, 1001, "Laptop", 5, LocalDate.of(2026, 6, 25), ProductType.DEFAULT);
        List<Product> batches = new ArrayList<>();
        batches.add(batch1);

        when(inventoryRepository.findByProductIdOrderByExpiryDateAsc(1001)).thenReturn(batches);

        DefaultInventoryHandler handler = new DefaultInventoryHandler();
        when(inventoryHandlerFactory.getHandler(ProductType.DEFAULT)).thenReturn(handler);

        InventoryUpdateRequest request = new InventoryUpdateRequest();
        request.setProductId(1001);
        request.setQuantity(100);

        assertThrows(InsufficientInventoryException.class, () -> {
            inventoryService.updateInventory(request);
        });
    }
}

