package com.example.medical.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SupplyDTO {
    private Long id;

    @NotBlank(message = "Tên vật tư không được trống")
    private String name;

    private String specification;
    private String provider;
    private String unit;
    private Integer quantity;  // Sẽ bị từ chối khi update
}