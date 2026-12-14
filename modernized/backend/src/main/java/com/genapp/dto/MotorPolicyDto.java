package com.genapp.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record MotorPolicyDto(
        Integer policyNumber,
        @NotNull(message = "customerNumber is required")
        Integer customerNumber,
        @NotNull(message = "issueDate is required (yyyy-MM-dd)")
        LocalDate issueDate,
        @NotNull(message = "expiryDate is required (yyyy-MM-dd)")
        LocalDate expiryDate,
        String lastChanged,
        Integer brokerId,
        @Size(max = 10, message = "exceeds maximum length 10")
        String brokersReference,
        @Min(0) @Max(999999)
        Integer payment,
        @NotBlank(message = "make is required")
        @Size(max = 15, message = "exceeds maximum length 15")
        String make,
        @NotBlank(message = "model is required")
        @Size(max = 15, message = "exceeds maximum length 15")
        String model,
        @NotNull @Min(0) @Max(999999)
        Integer value,
        @NotBlank(message = "regNumber is required")
        @Size(max = 7, message = "exceeds maximum length 7")
        String regNumber,
        @Size(max = 8, message = "exceeds maximum length 8")
        String colour,
        @NotNull @Min(0) @Max(9999)
        Short cc,
        @NotNull(message = "yearOfManufacture is required (yyyy-MM-dd)")
        LocalDate yearOfManufacture,
        @NotNull @Min(0) @Max(999999)
        Integer premium,
        @NotNull @Min(0) @Max(999999)
        Integer accidents
) {}
