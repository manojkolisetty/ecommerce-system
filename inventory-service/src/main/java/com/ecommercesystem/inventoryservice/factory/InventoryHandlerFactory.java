package com.ecommercesystem.inventoryservice.factory;

import com.ecommercesystem.inventoryservice.model.ProductType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Factory that returns the appropriate InventoryHandler based on ProductType.
 * This allows easy extension for new product types in the future.
 */
@Component
public class InventoryHandlerFactory {

    @Autowired
    private DefaultInventoryHandler defaultInventoryHandler;

    @Autowired
    private PerishableInventoryHandler perishableInventoryHandler;

    public InventoryHandler getHandler(ProductType productType) {
        if (productType == null) {
            return defaultInventoryHandler;
        }
        switch (productType) {
            case PERISHABLE:
                return perishableInventoryHandler;
            case DEFAULT:
            default:
                return defaultInventoryHandler;
        }
    }
}

