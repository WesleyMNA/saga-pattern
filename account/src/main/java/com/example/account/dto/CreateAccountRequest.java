package com.example.account.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateAccountRequest(
        @NotBlank(message = "Owner name is required")
        @Size(max = 150, message = "Owner name must not exceed 150 characters")
        String ownerName
) {
}
