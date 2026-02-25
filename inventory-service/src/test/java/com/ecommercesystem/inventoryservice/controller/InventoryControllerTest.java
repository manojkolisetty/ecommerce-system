package com.ecommercesystem.inventoryservice.controller;

import com.ecommercesystem.inventoryservice.dto.BatchDto;
import com.ecommercesystem.inventoryservice.dto.InventoryResponse;
import com.ecommercesystem.inventoryservice.dto.InventoryUpdateRequest;
import com.ecommercesystem.inventoryservice.dto.InventoryUpdateResponse;
import com.ecommercesystem.inventoryservice.service.InventoryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InventoryController.class)
class InventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InventoryService inventoryService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getInventoryByProductId_shouldReturn200() throws Exception {
        BatchDto batch1 = new BatchDto(1, 50, LocalDate.of(2026, 6, 25));
        BatchDto batch2 = new BatchDto(2, 30, LocalDate.of(2026, 12, 31));
        List<BatchDto> batches = Arrays.asList(batch1, batch2);

        InventoryResponse response = new InventoryResponse(1001, "Laptop", batches);

        org.mockito.Mockito.when(inventoryService.getInventoryByProductId(1001)).thenReturn(response);

        mockMvc.perform(get("/inventory/1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(1001))
                .andExpect(jsonPath("$.productName").value("Laptop"))
                .andExpect(jsonPath("$.batches.length()").value(2));
    }

    @Test
    void updateInventory_shouldReturn200() throws Exception {
        InventoryUpdateRequest request = new InventoryUpdateRequest(1001, 10);

        InventoryUpdateResponse response = new InventoryUpdateResponse();
        response.setProductId(1001);
        response.setQuantityDeducted(10);
        response.setUpdatedBatchIds(Arrays.asList(1));
        response.setMessage("Inventory updated successfully.");

        org.mockito.Mockito.when(inventoryService.updateInventory(org.mockito.ArgumentMatchers.any(InventoryUpdateRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/inventory/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(1001))
                .andExpect(jsonPath("$.message").value("Inventory updated successfully."));
    }
}

