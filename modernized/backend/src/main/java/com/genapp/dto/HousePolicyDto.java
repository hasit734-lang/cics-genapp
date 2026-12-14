package com.genapp.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record HousePolicyDto(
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
        @NotBlank(message = "propertyType is required")
        @Size(max = 15, message = "exceeds maximum length 15")
        String propertyType,
        @NotNull @Min(0) @Max(999)
        Short bedrooms,
        @NotNull @Min(0) @Max(99999999)
        Integer value,
        @Size(max = 20, message = "exceeds maximum length 20")
        String houseName,
        @Size(max = 4, message = "exceeds maximum length 4")
        String houseNumber,
        @NotBlank(message = "postcode is required")
        @Size(max = 8, message = "exceeds maximum length 8")
        String postcode
) {}
