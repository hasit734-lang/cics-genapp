package com.genapp.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record CommercialPolicyDto(
        Integer policyNumber,
        @NotNull(message = "customerNumber is required")
        Integer customerNumber,
        @NotNull(message = "issueDate is required (yyyy-MM-dd)")
        LocalDate issueDate,
        @NotNull(message = "expiryDate is required (yyyy-MM-dd)")
        LocalDate expiryDate,
        String lastChanged,
        String requestDate,
        LocalDate startDate,
        LocalDate renewalDate,
        @NotBlank(message = "address is required")
        @Size(max = 255, message = "exceeds maximum length 255")
        String address,
        @NotBlank(message = "zipcode is required")
        @Size(max = 8, message = "exceeds maximum length 8")
        String zipcode,
        @Size(max = 11, message = "exceeds maximum length 11")
        String latitudeN,
        @Size(max = 11, message = "exceeds maximum length 11")
        String longitudeW,
        @Size(max = 255, message = "exceeds maximum length 255")
        String customer,
        @NotBlank(message = "propertyType is required")
        @Size(max = 255, message = "exceeds maximum length 255")
        String propertyType,
        @Min(0) @Max(9999)
        Short firePeril,
        @Min(0) @Max(99999999)
        Integer firePremium,
        @Min(0) @Max(9999)
        Short crimePeril,
        @Min(0) @Max(99999999)
        Integer crimePremium,
        @Min(0) @Max(9999)
        Short floodPeril,
        @Min(0) @Max(99999999)
        Integer floodPremium,
        @Min(0) @Max(9999)
        Short weatherPeril,
        @Min(0) @Max(99999999)
        Integer weatherPremium,
        @Min(0) @Max(9999)
        Short status,
        @Size(max = 255, message = "exceeds maximum length 255")
        String rejectionReason
) {}
