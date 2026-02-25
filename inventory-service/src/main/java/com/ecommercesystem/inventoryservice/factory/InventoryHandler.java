package com.ecommercesystem.inventoryservice.factory;

import com.ecommercesystem.inventoryservice.model.Product;

import java.util.List;

public interface InventoryHandler {

    boolean canDeductInventory(List<Product> batches, long quantity);

    List<Integer> deductInventory(List<Product> batches, long quantity);
}
