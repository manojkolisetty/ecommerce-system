package com.ecommercesystem.inventoryservice.factory;

import com.ecommercesystem.inventoryservice.model.Product;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Perishable inventory handler — only deducts from non-expired batches.
 */
@Component
public class PerishableInventoryHandler implements InventoryHandler {

    @Override
    public boolean canDeductInventory(List<Product> batches, long quantity) {
        long total = 0;
        for (Product batch : batches) {
            if (batch.getExpiryDate().isAfter(LocalDate.now())) {
                total = total + batch.getQuantity();
            }
        }
        return total >= quantity;
    }

    @Override
    public List<Integer> deductInventory(List<Product> batches, long quantity) {
        List<Integer> updatedBatchIds = new ArrayList<>();
        long remaining = quantity;

        for (Product batch : batches) {
            if (remaining <= 0) {
                break;
            }
            // skip expired batches
            if (!batch.getExpiryDate().isAfter(LocalDate.now())) {
                continue;
            }
            long deduct = Math.min(batch.getQuantity(), remaining);
            batch.setQuantity(batch.getQuantity() - deduct);
            remaining = remaining - deduct;
            updatedBatchIds.add(batch.getBatchId());
        }

        return updatedBatchIds;
    }
}
