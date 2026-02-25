package com.ecommercesystem.inventoryservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BatchDto {
    private int batchId;
    private long quantity;
    private LocalDate expiryDate;
}

