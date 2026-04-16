package com.takeitclean.settings.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SetAliasRequest {
    @NotBlank(message = "Alias name is required")
    private String aliasName;
}
