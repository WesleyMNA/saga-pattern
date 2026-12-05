package com.example.transaction.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateTransferRequest(
        @NotBlank(message = "Source account number is required")
        @Size(max = 50, message = "Source account number must not exceed 50 characters")
        String sourceAccountNumber,

        @NotBlank(message = "Destination account number is required")
        @Size(max = 50, message = "Destination account number must not exceed 50 characters")
        String destinationAccountNumber,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0", inclusive = false, message = "Amount must be greater than zero")
        BigDecimal amount
) {

    @AssertTrue(message = "Source and destination accounts must be different")
    public boolean isAccountsDifferent() {
        return sourceAccountNumber == null
                || destinationAccountNumber == null
                || !sourceAccountNumber.equals(destinationAccountNumber);
    }
}
