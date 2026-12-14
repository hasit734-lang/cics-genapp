package com.genapp.controller;

import com.genapp.common.ApiResponse;
import com.genapp.dto.CustomerDto;
import com.genapp.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/{customerNumber}")
    public ResponseEntity<ApiResponse<CustomerDto>> inquire(@PathVariable Integer customerNumber) {
        CustomerDto customer = customerService.inquire(customerNumber);
        return ResponseEntity.ok(ApiResponse.ok("Customer retrieved", customer));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CustomerDto>> add(@Valid @RequestBody CustomerDto dto) {
        CustomerDto created = customerService.add(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("New Customer Inserted", created));
    }

    @PutMapping("/{customerNumber}")
    public ResponseEntity<ApiResponse<CustomerDto>> update(
            @PathVariable Integer customerNumber,
            @Valid @RequestBody CustomerDto dto) {
        CustomerDto updated = customerService.update(customerNumber, dto);
        return ResponseEntity.ok(ApiResponse.ok("Customer details updated", updated));
    }
}
