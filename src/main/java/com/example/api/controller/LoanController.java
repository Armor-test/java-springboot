package com.example.api.controller;

import com.example.api.dto.*;
import com.example.api.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/loans")
@RequiredArgsConstructor
@Tag(name = "Loans", description = "Loan management operations")
@SecurityRequirement(name = "bearerAuth")
public class LoanController {

    private final LoanService loanService;

    @GetMapping
    @Operation(summary = "Get all loans", description = "Retrieve all loans with pagination")
    @PreAuthorize("hasRole('LOAN_OFFICER') or hasRole('ADMIN')")
    public ResponseEntity<Page<LoanResponse>> getAllLoans(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            Pageable pageable) {
        return ResponseEntity.ok(loanService.getAllLoans(status, type, pageable));
    }

    @GetMapping("/{loanId}")
    @Operation(summary = "Get loan by ID", description = "Retrieve a specific loan")
    public ResponseEntity<LoanResponse> getLoanById(@PathVariable UUID loanId) {
        return ResponseEntity.ok(loanService.getLoanById(loanId));
    }

    @PostMapping("/apply")
    @Operation(summary = "Apply for loan", description = "Submit a new loan application")
    @ApiResponse(responseCode = "201", description = "Loan application submitted")
    public ResponseEntity<LoanApplicationResponse> applyForLoan(
            @Valid @RequestBody LoanApplicationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(loanService.applyForLoan(request));
    }

    @GetMapping("/applications")
    @Operation(summary = "Get loan applications", description = "Get all loan applications")
    @PreAuthorize("hasRole('LOAN_OFFICER') or hasRole('ADMIN')")
    public ResponseEntity<Page<LoanApplicationResponse>> getLoanApplications(
            @RequestParam(required = false) String status,
            Pageable pageable) {
        return ResponseEntity.ok(loanService.getLoanApplications(status, pageable));
    }

    @GetMapping("/applications/{applicationId}")
    @Operation(summary = "Get loan application", description = "Get specific loan application")
    public ResponseEntity<LoanApplicationResponse> getLoanApplication(
            @PathVariable UUID applicationId) {
        return ResponseEntity.ok(loanService.getLoanApplication(applicationId));
    }

    @PostMapping("/applications/{applicationId}/approve")
    @Operation(summary = "Approve loan", description = "Approve a loan application")
    @PreAuthorize("hasRole('LOAN_OFFICER') or hasRole('ADMIN')")
    public ResponseEntity<LoanResponse> approveLoan(
            @PathVariable UUID applicationId,
            @Valid @RequestBody ApproveLoanRequest request) {
        return ResponseEntity.ok(loanService.approveLoan(applicationId, request));
    }

    @PostMapping("/applications/{applicationId}/reject")
    @Operation(summary = "Reject loan", description = "Reject a loan application")
    @PreAuthorize("hasRole('LOAN_OFFICER') or hasRole('ADMIN')")
    public ResponseEntity<LoanApplicationResponse> rejectLoan(
            @PathVariable UUID applicationId,
            @Valid @RequestBody RejectLoanRequest request) {
        return ResponseEntity.ok(loanService.rejectLoan(applicationId, request));
    }

    @PostMapping("/{loanId}/disburse")
    @Operation(summary = "Disburse loan", description = "Disburse approved loan funds")
    @PreAuthorize("hasRole('LOAN_OFFICER') or hasRole('ADMIN')")
    public ResponseEntity<LoanResponse> disburseLoan(
            @PathVariable UUID loanId,
            @Valid @RequestBody DisburseLoanRequest request) {
        return ResponseEntity.ok(loanService.disburseLoan(loanId, request));
    }

    @GetMapping("/{loanId}/schedule")
    @Operation(summary = "Get repayment schedule", description = "Get loan repayment schedule")
    public ResponseEntity<List<RepaymentScheduleItem>> getRepaymentSchedule(
            @PathVariable UUID loanId) {
        return ResponseEntity.ok(loanService.getRepaymentSchedule(loanId));
    }

    @PostMapping("/{loanId}/repayment")
    @Operation(summary = "Make repayment", description = "Make a loan repayment")
    public ResponseEntity<RepaymentResponse> makeRepayment(
            @PathVariable UUID loanId,
            @Valid @RequestBody MakeRepaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(loanService.makeRepayment(loanId, request));
    }

    @GetMapping("/{loanId}/repayments")
    @Operation(summary = "Get repayment history", description = "Get loan repayment history")
    public ResponseEntity<Page<RepaymentResponse>> getRepaymentHistory(
            @PathVariable UUID loanId,
            Pageable pageable) {
        return ResponseEntity.ok(loanService.getRepaymentHistory(loanId, pageable));
    }

    @PostMapping("/{loanId}/prepay")
    @Operation(summary = "Prepay loan", description = "Make early loan repayment")
    public ResponseEntity<PrepaymentResponse> prepayLoan(
            @PathVariable UUID loanId,
            @Valid @RequestBody PrepaymentRequest request) {
        return ResponseEntity.ok(loanService.prepayLoan(loanId, request));
    }

    @GetMapping("/{loanId}/balance")
    @Operation(summary = "Get loan balance", description = "Get current loan balance")
    public ResponseEntity<LoanBalanceResponse> getLoanBalance(@PathVariable UUID loanId) {
        return ResponseEntity.ok(loanService.getLoanBalance(loanId));
    }

    @PostMapping("/calculate")
    @Operation(summary = "Calculate loan", description = "Calculate loan EMI and schedule")
    public ResponseEntity<LoanCalculationResponse> calculateLoan(
            @Valid @RequestBody LoanCalculationRequest request) {
        return ResponseEntity.ok(loanService.calculateLoan(request));
    }

    @GetMapping("/products")
    @Operation(summary = "Get loan products", description = "Get available loan products")
    public ResponseEntity<List<LoanProductResponse>> getLoanProducts() {
        return ResponseEntity.ok(loanService.getLoanProducts());
    }

    @PostMapping("/{loanId}/restructure")
    @Operation(summary = "Restructure loan", description = "Request loan restructuring")
    @PreAuthorize("hasRole('LOAN_OFFICER') or hasRole('ADMIN')")
    public ResponseEntity<LoanResponse> restructureLoan(
            @PathVariable UUID loanId,
            @Valid @RequestBody RestructureLoanRequest request) {
        return ResponseEntity.ok(loanService.restructureLoan(loanId, request));
    }

    @PostMapping("/{loanId}/write-off")
    @Operation(summary = "Write off loan", description = "Write off a non-performing loan")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LoanResponse> writeOffLoan(
            @PathVariable UUID loanId,
            @Valid @RequestBody WriteOffLoanRequest request) {
        return ResponseEntity.ok(loanService.writeOffLoan(loanId, request));
    }

    @GetMapping("/overdue")
    @Operation(summary = "Get overdue loans", description = "Get all overdue loans")
    @PreAuthorize("hasRole('LOAN_OFFICER') or hasRole('COLLECTIONS') or hasRole('ADMIN')")
    public ResponseEntity<Page<LoanResponse>> getOverdueLoans(Pageable pageable) {
        return ResponseEntity.ok(loanService.getOverdueLoans(pageable));
    }
}
