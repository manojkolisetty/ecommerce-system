package com.ecommercesystem.inventoryservice.service;

import com.ecommercesystem.inventoryservice.dto.InventoryUpdateRequest;
import com.ecommercesystem.inventoryservice.dto.InventoryUpdateResponse;
import com.ecommercesystem.inventoryservice.exception.InsufficientInventoryException;
import com.ecommercesystem.inventoryservice.exception.ProductNotFoundException;
import com.ecommercesystem.inventoryservice.factory.InventoryHandler;
import com.ecommercesystem.inventoryservice.factory.InventoryHandlerFactory;
import com.ecommercesystem.inventoryservice.model.Product;
import com.ecommercesystem.inventoryservice.model.ProductType;
import com.ecommercesystem.inventoryservice.repository.InventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceUnitTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private InventoryHandlerFactory inventoryHandlerFactory;

    @InjectMocks
    private InventoryService inventoryService;

    private List<Product> testBatches;

    @BeforeEach
    void setUp() {
        testBatches = new ArrayList<>();

        Product batch1 = new Product();
        batch1.setBatchId(1);
        batch1.setProductId(1001);
        batch1.setProductName("Laptop");
        batch1.setQuantity(50);
        batch1.setExpiryDate(LocalDate.of(2026, 6, 25));
        batch1.setProductType(ProductType.DEFAULT);
        testBatches.add(batch1);

        Product batch2 = new Product();
        batch2.setBatchId(2);
        batch2.setProductId(1001);
        batch2.setProductName("Laptop");
        batch2.setQuantity(30);
        batch2.setExpiryDate(LocalDate.of(2026, 8, 15));
        batch2.setProductType(ProductType.DEFAULT);
        testBatches.add(batch2);
    }

    @Test
    void getInventoryByProductId_shouldReturnBatches() {
        when(inventoryRepository.findByProductIdOrderByExpiryDateAsc(1001))
                .thenReturn(testBatches);

        var response = inventoryService.getInventoryByProductId(1001);

        assertNotNull(response);
        assertEquals(1001, response.getProductId());
        assertEquals("Laptop", response.getProductName());
        assertEquals(2, response.getBatches().size());
    }

    @Test
    void getInventoryByProductId_shouldThrowExceptionForUnknownProduct() {
        when(inventoryRepository.findByProductIdOrderByExpiryDateAsc(9999))
                .thenReturn(new ArrayList<>());

        assertThrows(ProductNotFoundException.class,
                () -> inventoryService.getInventoryByProductId(9999));
    }

    @Test
    void getInventoryByProductId_batchesShouldBeSortedByExpiryDate() {
        when(inventoryRepository.findByProductIdOrderByExpiryDateAsc(1001))
                .thenReturn(testBatches);

        var response = inventoryService.getInventoryByProductId(1001);

        assertEquals(LocalDate.of(2026, 6, 25), response.getBatches().get(0).getExpiryDate());
        assertEquals(LocalDate.of(2026, 8, 15), response.getBatches().get(1).getExpiryDate());
    }

    @Test
    void updateInventory_shouldDeductInventorySuccessfully() {
        InventoryUpdateRequest request = new InventoryUpdateRequest();
        request.setProductId(1001);
        request.setQuantity(20);

        InventoryHandler mockHandler = mock(InventoryHandler.class);
        List<Integer> updatedBatchIds = new ArrayList<>();
        updatedBatchIds.add(1);

        when(inventoryRepository.findByProductIdOrderByExpiryDateAsc(1001))
                .thenReturn(testBatches);
        when(inventoryHandlerFactory.getHandler(ProductType.DEFAULT))
                .thenReturn(mockHandler);
        when(mockHandler.canDeductInventory(anyList(), eq(20L))).thenReturn(true);
        when(mockHandler.deductInventory(anyList(), eq(20L))).thenReturn(updatedBatchIds);

        var response = inventoryService.updateInventory(request);

        assertNotNull(response);
        assertEquals(1001, response.getProductId());
        assertEquals("Laptop", response.getProductName());
        assertEquals(20, response.getQuantityDeducted());
    }

    @Test
    void updateInventory_shouldThrowExceptionForInsufficientInventory() {
        InventoryUpdateRequest request = new InventoryUpdateRequest();
        request.setProductId(1001);
        request.setQuantity(99999);

        InventoryHandler mockHandler = mock(InventoryHandler.class);

        when(inventoryRepository.findByProductIdOrderByExpiryDateAsc(1001))
                .thenReturn(testBatches);
        when(inventoryHandlerFactory.getHandler(ProductType.DEFAULT))
                .thenReturn(mockHandler);
        when(mockHandler.canDeductInventory(anyList(), eq(99999L))).thenReturn(false);

        assertThrows(InsufficientInventoryException.class,
                () -> inventoryService.updateInventory(request));
    }

    @Test
    void updateInventory_shouldThrowExceptionForUnknownProduct() {
        InventoryUpdateRequest request = new InventoryUpdateRequest();
        request.setProductId(9999);
        request.setQuantity(10);

        when(inventoryRepository.findByProductIdOrderByExpiryDateAsc(9999))
                .thenReturn(new ArrayList<>());

        assertThrows(ProductNotFoundException.class,
                () -> inventoryService.updateInventory(request));
    }

    @Test
    void updateInventory_shouldReturnUpdatedBatchIds() {
        InventoryUpdateRequest request = new InventoryUpdateRequest();
        request.setProductId(1001);
        request.setQuantity(10);

        InventoryHandler mockHandler = mock(InventoryHandler.class);
        List<Integer> expectedBatchIds = new ArrayList<>();
        expectedBatchIds.add(1);
        expectedBatchIds.add(2);

        when(inventoryRepository.findByProductIdOrderByExpiryDateAsc(1001))
                .thenReturn(testBatches);
        when(inventoryHandlerFactory.getHandler(ProductType.DEFAULT))
                .thenReturn(mockHandler);
        when(mockHandler.canDeductInventory(anyList(), eq(10L))).thenReturn(true);
        when(mockHandler.deductInventory(anyList(), eq(10L))).thenReturn(expectedBatchIds);

        var response = inventoryService.updateInventory(request);

        assertEquals(expectedBatchIds, response.getUpdatedBatchIds());
    }
}

