package com.takeitclean.device.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SensorDataRequest {
    @NotBlank private String ipAddress;
    @NotNull private Double rawValue;
    private String timestamp;
}
