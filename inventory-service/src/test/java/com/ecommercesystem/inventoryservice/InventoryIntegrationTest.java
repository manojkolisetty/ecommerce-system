package com.ecommercesystem.inventoryservice;

import com.ecommercesystem.inventoryservice.dto.InventoryUpdateRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class InventoryIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void getInventoryByProductId_shouldReturnBatches() {
        ResponseEntity<String> response = restTemplate.getForEntity("/inventory/1001", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().contains("Laptop"));
        assertTrue(response.getBody().contains("1001"));
    }

    @Test
    void getInventoryByProductId_shouldReturn404ForUnknownProduct() {
        ResponseEntity<String> response = restTemplate.getForEntity("/inventory/9999", String.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void updateInventory_shouldDeductStock() {
        InventoryUpdateRequest request = new InventoryUpdateRequest();
        request.setProductId(1001);
        request.setQuantity(5);

        ResponseEntity<String> response = restTemplate.postForEntity("/inventory/update", request, String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().contains("Inventory updated successfully."));
    }

    @Test
    void updateInventory_shouldReturn400WhenInsufficientStock() {
        InventoryUpdateRequest request = new InventoryUpdateRequest();
        request.setProductId(1001);
        request.setQuantity(99999);

        ResponseEntity<String> response = restTemplate.postForEntity("/inventory/update", request, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}

