package com.genapp.controller;

import com.genapp.common.ApiResponse;
import com.genapp.common.GenAppException;
import com.genapp.dto.*;
import com.genapp.service.PolicyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/policies")
public class PolicyController {
    private final PolicyService policyService;

    public PolicyController(PolicyService policyService) {
        this.policyService = policyService;
    }

    // ---------- MOTOR (SSP1) ----------

    @GetMapping("/motor/{customerNumber}/{policyNumber}")
    public ResponseEntity<ApiResponse<MotorPolicyDto>> inquireMotor(
            @PathVariable Integer customerNumber, @PathVariable Integer policyNumber) {
        return ResponseEntity.ok(ApiResponse.ok("Motor policy retrieved",
                policyService.inquireMotor(customerNumber, policyNumber)));
    }

    @PostMapping("/motor")
    public ResponseEntity<ApiResponse<MotorPolicyDto>> addMotor(@Valid @RequestBody MotorPolicyDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("New Motor Policy Inserted", policyService.addMotor(dto)));
    }

    @PutMapping("/motor/{customerNumber}/{policyNumber}")
    public ResponseEntity<ApiResponse<MotorPolicyDto>> updateMotor(
            @PathVariable Integer customerNumber,
            @PathVariable Integer policyNumber,
            @Valid @RequestBody MotorPolicyDto dto) {
        return ResponseEntity.ok(ApiResponse.ok("Motor Policy Updated",
                policyService.updateMotor(customerNumber, policyNumber, dto)));
    }

    @DeleteMapping("/motor/{customerNumber}/{policyNumber}")
    public ResponseEntity<ApiResponse<Void>> deleteMotor(
            @PathVariable Integer customerNumber, @PathVariable Integer policyNumber) {
        policyService.deleteMotor(customerNumber, policyNumber);
        return ResponseEntity.ok(ApiResponse.ok("Motor Policy Deleted", null));
    }

    // ---------- ENDOWMENT (SSP2) ----------

    @GetMapping("/endowment/{customerNumber}/{policyNumber}")
    public ResponseEntity<ApiResponse<EndowmentPolicyDto>> inquireEndowment(
            @PathVariable Integer customerNumber, @PathVariable Integer policyNumber) {
        return ResponseEntity.ok(ApiResponse.ok("Endowment policy retrieved",
                policyService.inquireEndowment(customerNumber, policyNumber)));
    }

    @PostMapping("/endowment")
    public ResponseEntity<ApiResponse<EndowmentPolicyDto>> addEndowment(@Valid @RequestBody EndowmentPolicyDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("New Endowment Policy Inserted", policyService.addEndowment(dto)));
    }

    @PutMapping("/endowment/{customerNumber}/{policyNumber}")
    public ResponseEntity<ApiResponse<EndowmentPolicyDto>> updateEndowment(
            @PathVariable Integer customerNumber,
            @PathVariable Integer policyNumber,
            @Valid @RequestBody EndowmentPolicyDto dto) {
        return ResponseEntity.ok(ApiResponse.ok("Endowment Policy Updated",
                policyService.updateEndowment(customerNumber, policyNumber, dto)));
    }

    @DeleteMapping("/endowment/{customerNumber}/{policyNumber}")
    public ResponseEntity<ApiResponse<Void>> deleteEndowment(
            @PathVariable Integer customerNumber, @PathVariable Integer policyNumber) {
        policyService.deleteEndowment(customerNumber, policyNumber);
        return ResponseEntity.ok(ApiResponse.ok("Endowment Policy Deleted", null));
    }

    // ---------- HOUSE (SSP3) ----------

    @GetMapping("/house/{customerNumber}/{policyNumber}")
    public ResponseEntity<ApiResponse<HousePolicyDto>> inquireHouse(
            @PathVariable Integer customerNumber, @PathVariable Integer policyNumber) {
        return ResponseEntity.ok(ApiResponse.ok("House policy retrieved",
                policyService.inquireHouse(customerNumber, policyNumber)));
    }

    @PostMapping("/house")
    public ResponseEntity<ApiResponse<HousePolicyDto>> addHouse(@Valid @RequestBody HousePolicyDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("New House Policy Inserted", policyService.addHouse(dto)));
    }

    @PutMapping("/house/{customerNumber}/{policyNumber}")
    public ResponseEntity<ApiResponse<HousePolicyDto>> updateHouse(
            @PathVariable Integer customerNumber,
            @PathVariable Integer policyNumber,
            @Valid @RequestBody HousePolicyDto dto) {
        return ResponseEntity.ok(ApiResponse.ok("House Policy Updated",
                policyService.updateHouse(customerNumber, policyNumber, dto)));
    }

    @DeleteMapping("/house/{customerNumber}/{policyNumber}")
    public ResponseEntity<ApiResponse<Void>> deleteHouse(
            @PathVariable Integer customerNumber, @PathVariable Integer policyNumber) {
        policyService.deleteHouse(customerNumber, policyNumber);
        return ResponseEntity.ok(ApiResponse.ok("House Policy Deleted", null));
    }

    // ---------- COMMERCIAL (SSP4) ----------

    @GetMapping("/commercial/{customerNumber}/{policyNumber}")
    public ResponseEntity<ApiResponse<CommercialPolicyDto>> inquireCommercial(
            @PathVariable Integer customerNumber, @PathVariable Integer policyNumber) {
        return ResponseEntity.ok(ApiResponse.ok("Commercial policy retrieved",
                policyService.inquireCommercialExact(customerNumber, policyNumber)));
    }

    @GetMapping("/commercial")
    public ResponseEntity<ApiResponse<List<CommercialPolicyDto>>> searchCommercial(
            @RequestParam(required = false) Integer customerNumber,
            @RequestParam(required = false) Integer policyNumber,
            @RequestParam(required = false) String postcode) {
        return ResponseEntity.ok(ApiResponse.ok("Commercial policies retrieved",
                policyService.searchCommercial(customerNumber, policyNumber, postcode)));
    }

    @PostMapping("/commercial")
    public ResponseEntity<ApiResponse<CommercialPolicyDto>> addCommercial(@Valid @RequestBody CommercialPolicyDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("New Commercial Policy Inserted", policyService.addCommercial(dto)));
    }

    @PutMapping("/commercial/{customerNumber}/{policyNumber}")
    public ResponseEntity<ApiResponse<Void>> updateCommercialUnsupported() {
        throw GenAppException.unsupported("Commercial policy update is not supported in GenApp (SSP4)");
    }

    @DeleteMapping("/commercial/{customerNumber}/{policyNumber}")
    public ResponseEntity<ApiResponse<Void>> deleteCommercial(
            @PathVariable Integer customerNumber, @PathVariable Integer policyNumber) {
        policyService.deleteCommercial(customerNumber, policyNumber);
        return ResponseEntity.ok(ApiResponse.ok("Commercial Policy Deleted", null));
    }
}
