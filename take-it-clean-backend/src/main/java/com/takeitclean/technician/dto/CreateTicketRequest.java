package com.takeitclean.technician.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateTicketRequest {
    @NotNull private Long deviceId;
    private String description;
}
