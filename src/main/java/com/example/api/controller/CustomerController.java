package com.example.api.controller;

import com.example.api.dto.*;
import com.example.api.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Tag(name = "Customers", description = "Customer management operations")
@SecurityRequirement(name = "bearerAuth")
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    @Operation(summary = "Get all customers", description = "Retrieve all customers with pagination")
    @PreAuthorize("hasRole('BANKER') or hasRole('ADMIN')")
    public ResponseEntity<Page<CustomerResponse>> getAllCustomers(Pageable pageable) {
        return ResponseEntity.ok(customerService.getAllCustomers(pageable));
    }

    @GetMapping("/{customerId}")
    @Operation(summary = "Get customer by ID", description = "Retrieve a specific customer")
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable UUID customerId) {
        return ResponseEntity.ok(customerService.getCustomerById(customerId));
    }

    @PostMapping
    @Operation(summary = "Create customer", description = "Register a new customer")
    @PreAuthorize("hasRole('BANKER') or hasRole('ADMIN')")
    @ApiResponse(responseCode = "201", description = "Customer created")
    public ResponseEntity<CustomerResponse> createCustomer(
            @Valid @RequestBody CreateCustomerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(customerService.createCustomer(request));
    }

    @PutMapping("/{customerId}")
    @Operation(summary = "Update customer", description = "Update customer details")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable UUID customerId,
            @Valid @RequestBody UpdateCustomerRequest request) {
        return ResponseEntity.ok(customerService.updateCustomer(customerId, request));
    }

    @DeleteMapping("/{customerId}")
    @Operation(summary = "Delete customer", description = "Delete a customer")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCustomer(@PathVariable UUID customerId) {
        customerService.deleteCustomer(customerId);
    }

    @GetMapping("/{customerId}/accounts")
    @Operation(summary = "Get customer accounts", description = "Get all accounts for a customer")
    public ResponseEntity<List<AccountResponse>> getCustomerAccounts(@PathVariable UUID customerId) {
        return ResponseEntity.ok(customerService.getCustomerAccounts(customerId));
    }

    @PostMapping(value = "/{customerId}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload document", description = "Upload KYC document for customer")
    public ResponseEntity<DocumentResponse> uploadDocument(
            @PathVariable UUID customerId,
            @RequestParam("file") MultipartFile file,
            @RequestParam("documentType") String documentType) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(customerService.uploadDocument(customerId, file, documentType));
    }

    @GetMapping("/{customerId}/documents")
    @Operation(summary = "Get documents", description = "Get all documents for a customer")
    public ResponseEntity<List<DocumentResponse>> getCustomerDocuments(@PathVariable UUID customerId) {
        return ResponseEntity.ok(customerService.getDocuments(customerId));
    }

    @GetMapping("/{customerId}/documents/{documentId}")
    @Operation(summary = "Download document", description = "Download a specific document")
    public ResponseEntity<byte[]> downloadDocument(
            @PathVariable UUID customerId,
            @PathVariable UUID documentId) {
        return customerService.downloadDocument(customerId, documentId);
    }

    @DeleteMapping("/{customerId}/documents/{documentId}")
    @Operation(summary = "Delete document", description = "Delete a document")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDocument(
            @PathVariable UUID customerId,
            @PathVariable UUID documentId) {
        customerService.deleteDocument(customerId, documentId);
    }

    @PostMapping("/{customerId}/kyc/initiate")
    @Operation(summary = "Initiate KYC", description = "Start KYC verification process")
    @PreAuthorize("hasRole('COMPLIANCE') or hasRole('ADMIN')")
    public ResponseEntity<KycResponse> initiateKyc(@PathVariable UUID customerId) {
        return ResponseEntity.ok(customerService.initiateKyc(customerId));
    }

    @GetMapping("/{customerId}/kyc/status")
    @Operation(summary = "Get KYC status", description = "Get KYC verification status")
    public ResponseEntity<KycResponse> getKycStatus(@PathVariable UUID customerId) {
        return ResponseEntity.ok(customerService.getKycStatus(customerId));
    }

    @PostMapping("/{customerId}/kyc/verify")
    @Operation(summary = "Verify KYC", description = "Complete KYC verification")
    @PreAuthorize("hasRole('COMPLIANCE') or hasRole('ADMIN')")
    public ResponseEntity<KycResponse> verifyKyc(
            @PathVariable UUID customerId,
            @Valid @RequestBody KycVerificationRequest request) {
        return ResponseEntity.ok(customerService.verifyKyc(customerId, request));
    }

    @GetMapping("/{customerId}/risk-profile")
    @Operation(summary = "Get risk profile", description = "Get customer risk profile")
    @PreAuthorize("hasRole('COMPLIANCE') or hasRole('ADMIN')")
    public ResponseEntity<RiskProfileResponse> getRiskProfile(@PathVariable UUID customerId) {
        return ResponseEntity.ok(customerService.getRiskProfile(customerId));
    }

    @PutMapping("/{customerId}/risk-profile")
    @Operation(summary = "Update risk profile", description = "Update customer risk profile")
    @PreAuthorize("hasRole('COMPLIANCE') or hasRole('ADMIN')")
    public ResponseEntity<RiskProfileResponse> updateRiskProfile(
            @PathVariable UUID customerId,
            @Valid @RequestBody UpdateRiskProfileRequest request) {
        return ResponseEntity.ok(customerService.updateRiskProfile(customerId, request));
    }

    @GetMapping("/search")
    @Operation(summary = "Search customers", description = "Search customers by criteria")
    @PreAuthorize("hasRole('BANKER') or hasRole('ADMIN')")
    public ResponseEntity<Page<CustomerResponse>> searchCustomers(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String idNumber,
            Pageable pageable) {
        return ResponseEntity.ok(customerService.searchCustomers(name, email, phone, idNumber, pageable));
    }

    @PostMapping("/{customerId}/notes")
    @Operation(summary = "Add customer note", description = "Add a note to customer record")
    @PreAuthorize("hasRole('BANKER') or hasRole('ADMIN')")
    public ResponseEntity<CustomerNoteResponse> addNote(
            @PathVariable UUID customerId,
            @Valid @RequestBody AddCustomerNoteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(customerService.addNote(customerId, request));
    }

    @GetMapping("/{customerId}/notes")
    @Operation(summary = "Get customer notes", description = "Get all notes for a customer")
    @PreAuthorize("hasRole('BANKER') or hasRole('ADMIN')")
    public ResponseEntity<List<CustomerNoteResponse>> getCustomerNotes(@PathVariable UUID customerId) {
        return ResponseEntity.ok(customerService.getNotes(customerId));
    }
}
