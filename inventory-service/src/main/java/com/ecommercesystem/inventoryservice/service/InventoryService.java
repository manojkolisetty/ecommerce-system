package com.ecommercesystem.inventoryservice.service;

import com.ecommercesystem.inventoryservice.dto.BatchDto;
import com.ecommercesystem.inventoryservice.dto.InventoryResponse;
import com.ecommercesystem.inventoryservice.dto.InventoryUpdateRequest;
import com.ecommercesystem.inventoryservice.dto.InventoryUpdateResponse;
import com.ecommercesystem.inventoryservice.exception.InsufficientInventoryException;
import com.ecommercesystem.inventoryservice.exception.ProductNotFoundException;
import com.ecommercesystem.inventoryservice.factory.InventoryHandler;
import com.ecommercesystem.inventoryservice.factory.InventoryHandlerFactory;
import com.ecommercesystem.inventoryservice.model.Product;
import com.ecommercesystem.inventoryservice.model.ProductType;
import com.ecommercesystem.inventoryservice.repository.InventoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class InventoryService {

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private InventoryHandlerFactory inventoryHandlerFactory;

    public InventoryResponse getInventoryByProductId(long productId) {
        List<Product> batches = inventoryRepository.findByProductIdOrderByExpiryDateAsc(productId);

        if (batches.isEmpty()) {
            throw new ProductNotFoundException("Product not found with id: " + productId);
        }

        String productName = batches.get(0).getProductName();

        List<BatchDto> batchDtos = new ArrayList<>();
        for (Product b : batches) {
            BatchDto dto = new BatchDto();
            dto.setBatchId(b.getBatchId());
            dto.setQuantity(b.getQuantity());
            dto.setExpiryDate(b.getExpiryDate());
            batchDtos.add(dto);
        }

        InventoryResponse response = new InventoryResponse();
        response.setProductId(productId);
        response.setProductName(productName);
        response.setBatches(batchDtos);
        return response;
    }

    @Transactional
    public InventoryUpdateResponse updateInventory(InventoryUpdateRequest request) {
        List<Product> batches = inventoryRepository.findByProductIdOrderByExpiryDateAsc(request.getProductId());

        if (batches.isEmpty()) {
            throw new ProductNotFoundException("Product not found with id: " + request.getProductId());
        }

        // Use Factory Pattern to get the appropriate handler
        ProductType productType = batches.get(0).getProductType();
        InventoryHandler handler = inventoryHandlerFactory.getHandler(productType);

        if (!handler.canDeductInventory(batches, request.getQuantity())) {
            throw new InsufficientInventoryException(
                    "Insufficient inventory for product id: " + request.getProductId());
        }

        List<Integer> updatedBatchIds = handler.deductInventory(batches, request.getQuantity());
        inventoryRepository.saveAll(batches);

        InventoryUpdateResponse response = new InventoryUpdateResponse();
        response.setProductId(request.getProductId());
        response.setProductName(batches.get(0).getProductName());
        response.setQuantityDeducted(request.getQuantity());
        response.setUpdatedBatchIds(updatedBatchIds);
        response.setMessage("Inventory updated successfully.");
        return response;
    }
}
