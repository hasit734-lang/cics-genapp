package com.genapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CustomerDto(
        Integer customerNumber,
        @NotBlank(message = "firstName is required")
        @Size(max = 10, message = "exceeds maximum length 10")
        String firstName,
        @NotBlank(message = "lastName is required")
        @Size(max = 20, message = "exceeds maximum length 20")
        String lastName,
        @NotNull(message = "dateOfBirth is required (yyyy-MM-dd)")
        LocalDate dateOfBirth,
        @Size(max = 20, message = "exceeds maximum length 20")
        String houseName,
        @Size(max = 4, message = "exceeds maximum length 4")
        String houseNumber,
        @Size(max = 8, message = "exceeds maximum length 8")
        String postcode,
        @Size(max = 20, message = "exceeds maximum length 20")
        String phoneHome,
        @Size(max = 20, message = "exceeds maximum length 20")
        String phoneMobile,
        @Size(max = 100, message = "exceeds maximum length 100")
        String emailAddress,
        Long numPolicies
) {}
