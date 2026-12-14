package com.genapp.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record EndowmentPolicyDto(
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
        @NotBlank @Pattern(regexp = "[YyNn]", message = "must be Y or N")
        String withProfits,
        @NotBlank @Pattern(regexp = "[YyNn]", message = "must be Y or N")
        String equities,
        @NotBlank @Pattern(regexp = "[YyNn]", message = "must be Y or N")
        String managedFund,
        @NotBlank(message = "fundName is required")
        @Size(max = 10, message = "exceeds maximum length 10")
        String fundName,
        @NotNull @Min(0) @Max(99)
        Short term,
        @NotNull @Min(0) @Max(999999)
        Integer sumAssured,
        @NotBlank(message = "lifeAssured is required")
        @Size(max = 31, message = "exceeds maximum length 31")
        String lifeAssured,
        @Size(max = 32606, message = "exceeds maximum length 32606")
        String paddingData
) {}
