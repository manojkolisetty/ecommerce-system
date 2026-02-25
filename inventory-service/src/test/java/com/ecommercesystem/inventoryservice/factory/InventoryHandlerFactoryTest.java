package com.ecommercesystem.inventoryservice.factory;

import com.ecommercesystem.inventoryservice.model.Product;
import com.ecommercesystem.inventoryservice.model.ProductType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InventoryHandlerFactoryTest {

    private InventoryHandlerFactory factory;
    private DefaultInventoryHandler defaultHandler;
    private PerishableInventoryHandler perishableHandler;

    @BeforeEach
    void setUp() {
        defaultHandler = new DefaultInventoryHandler();
        perishableHandler = new PerishableInventoryHandler();
        factory = new InventoryHandlerFactory();
        // Manually inject handlers for testing
        try {
            java.lang.reflect.Field defaultField = InventoryHandlerFactory.class.getDeclaredField("defaultInventoryHandler");
            defaultField.setAccessible(true);
            defaultField.set(factory, defaultHandler);

            java.lang.reflect.Field perishableField = InventoryHandlerFactory.class.getDeclaredField("perishableInventoryHandler");
            perishableField.setAccessible(true);
            perishableField.set(factory, perishableHandler);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void getHandler_shouldReturnDefaultHandlerForDefault() {
        InventoryHandler handler = factory.getHandler(ProductType.DEFAULT);
        assertTrue(handler instanceof DefaultInventoryHandler);
    }

    @Test
    void getHandler_shouldReturnPerishableHandlerForPerishable() {
        InventoryHandler handler = factory.getHandler(ProductType.PERISHABLE);
        assertTrue(handler instanceof PerishableInventoryHandler);
    }

    @Test
    void getHandler_shouldReturnDefaultHandlerForNull() {
        InventoryHandler handler = factory.getHandler(null);
        assertTrue(handler instanceof DefaultInventoryHandler);
    }

    @Test
    void defaultHandler_shouldDeductFromEarliestBatchFirst() {
        List<Product> batches = new ArrayList<>();

        Product batch1 = new Product();
        batch1.setBatchId(1);
        batch1.setQuantity(10);
        batch1.setExpiryDate(LocalDate.of(2026, 1, 1));
        batches.add(batch1);

        Product batch2 = new Product();
        batch2.setBatchId(2);
        batch2.setQuantity(20);
        batch2.setExpiryDate(LocalDate.of(2026, 2, 1));
        batches.add(batch2);

        InventoryHandler handler = factory.getHandler(ProductType.DEFAULT);
        List<Integer> updated = handler.deductInventory(batches, 15);

        assertEquals(0, batch1.getQuantity());
        assertEquals(15, batch2.getQuantity());
        assertTrue(updated.contains(1));
        assertTrue(updated.contains(2));
    }

    @Test
    void perishableHandler_shouldOnlyDeductFromNonExpiredBatches() {
        LocalDate today = LocalDate.now();
        List<Product> batches = new ArrayList<>();

        Product batch1 = new Product();
        batch1.setBatchId(1);
        batch1.setQuantity(10);
        batch1.setExpiryDate(today.minusDays(1)); // Expired
        batches.add(batch1);

        Product batch2 = new Product();
        batch2.setBatchId(2);
        batch2.setQuantity(20);
        batch2.setExpiryDate(today.plusDays(30)); // Not expired
        batches.add(batch2);

        InventoryHandler handler = factory.getHandler(ProductType.PERISHABLE);

        // Should only be able to deduct from batch2
        assertTrue(handler.canDeductInventory(batches, 15));
        assertFalse(handler.canDeductInventory(batches, 25)); // Total is 30 but only 20 is available

        // After deduction, batch1 should remain unchanged
        List<Integer> updated = handler.deductInventory(batches, 15);
        assertEquals(10, batch1.getQuantity()); // Should not change
        assertEquals(5, batch2.getQuantity());
        assertTrue(updated.contains(2));
        assertFalse(updated.contains(1));
    }
}

