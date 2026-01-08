package com.example.api.controller;

import com.example.api.dto.*;
import com.example.api.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@Tag(name = "Accounts", description = "Account management operations")
@SecurityRequirement(name = "bearerAuth")
public class AccountController {

    private final AccountService accountService;

    @GetMapping
    @Operation(summary = "Get all accounts", description = "Retrieve all accounts with pagination")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Accounts retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<Page<AccountResponse>> getAllAccounts(Pageable pageable) {
        return ResponseEntity.ok(accountService.getAllAccounts(pageable));
    }

    @GetMapping("/{accountId}")
    @Operation(summary = "Get account by ID", description = "Retrieve a specific account by its ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Account found"),
        @ApiResponse(responseCode = "404", description = "Account not found")
    })
    public ResponseEntity<AccountResponse> getAccountById(
            @Parameter(description = "Account ID") @PathVariable UUID accountId) {
        return ResponseEntity.ok(accountService.getAccountById(accountId));
    }

    @GetMapping("/{accountId}")
    @Operation(summary = "Get account by ID", description = "Retrieve a specific account by its ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Account found"),
        @ApiResponse(responseCode = "404", description = "Account not found")
    })
    public ResponseEntity<AccountResponse> getAccountById(
            @Parameter(description = "Account ID") @PathVariable UUID accountId) {
        return ResponseEntity.ok(accountService.getAccountById(accountId));
    }
    
    @PostMapping
    @Operation(summary = "Create new account", description = "Create a new bank account")
    @ApiResponse(responseCode = "201", description = "Account created successfully")
    @PreAuthorize("hasRole('ADMIN') or hasRole('BANKER')")
    public ResponseEntity<AccountResponse> createAccount(
            @Valid @RequestBody CreateAccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accountService.createAccount(request));
    }

    @PutMapping("/{accountId}")
    @Operation(summary = "Update account", description = "Update account details")
    @PreAuthorize("hasRole('ADMIN') or hasRole('BANKER')")
    public ResponseEntity<AccountResponse> updateAccount(
            @PathVariable UUID accountId,
            @Valid @RequestBody UpdateAccountRequest request) {
        return ResponseEntity.ok(accountService.updateAccount(accountId, request));
    }

    @PatchMapping("/{accountId}/status")
    @Operation(summary = "Update account status", description = "Activate, suspend, or close account")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AccountResponse> updateAccountStatus(
            @PathVariable UUID accountId,
            @Valid @RequestBody UpdateAccountStatusRequest request) {
        return ResponseEntity.ok(accountService.updateAccountStatus(accountId, request));
    }

    @DeleteMapping("/{accountId}")
    @Operation(summary = "Close account", description = "Close a bank account")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void closeAccount(@PathVariable UUID accountId) {
        accountService.closeAccount(accountId);
    }

    @GetMapping("/{accountId}/balance")
    @Operation(summary = "Get account balance", description = "Retrieve current account balance")
    public ResponseEntity<BalanceResponse> getAccountBalance(@PathVariable UUID accountId) {
        return ResponseEntity.ok(accountService.getBalance(accountId));
    }

    @GetMapping("/{accountId}/transactions")
    @Operation(summary = "Get account transactions", description = "Retrieve transaction history for an account")
    public ResponseEntity<Page<TransactionResponse>> getAccountTransactions(
            @PathVariable UUID accountId,
            Pageable pageable) {
        return ResponseEntity.ok(accountService.getTransactions(accountId, pageable));
    }

    @PostMapping("/{accountId}/freeze")
    @Operation(summary = "Freeze account", description = "Temporarily freeze an account")
    @PreAuthorize("hasRole('ADMIN') or hasRole('COMPLIANCE')")
    public ResponseEntity<AccountResponse> freezeAccount(
            @PathVariable UUID accountId,
            @RequestBody FreezeAccountRequest request) {
        return ResponseEntity.ok(accountService.freezeAccount(accountId, request));
    }

    @PostMapping("/{accountId}/unfreeze")
    @Operation(summary = "Unfreeze account", description = "Remove freeze from an account")
    @PreAuthorize("hasRole('ADMIN') or hasRole('COMPLIANCE')")
    public ResponseEntity<AccountResponse> unfreezeAccount(@PathVariable UUID accountId) {
        return ResponseEntity.ok(accountService.unfreezeAccount(accountId));
    }

    @GetMapping("/{accountId}/statements")
    @Operation(summary = "Get account statements", description = "Retrieve account statements")
    public ResponseEntity<List<StatementResponse>> getAccountStatements(
            @PathVariable UUID accountId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return ResponseEntity.ok(accountService.getStatements(accountId, startDate, endDate));
    }

    @PostMapping("/{accountId}/statements/generate")
    @Operation(summary = "Generate statement", description = "Generate a new account statement")
    public ResponseEntity<StatementResponse> generateStatement(
            @PathVariable UUID accountId,
            @Valid @RequestBody GenerateStatementRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accountService.generateStatement(accountId, request));
    }

    @GetMapping("/search")
    @Operation(summary = "Search accounts", description = "Search accounts by various criteria")
    public ResponseEntity<Page<AccountResponse>> searchAccounts(
            @RequestParam(required = false) String accountNumber,
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) String accountType,
            Pageable pageable) {
        return ResponseEntity.ok(accountService.searchAccounts(accountNumber, customerName, accountType, pageable));
    }

    @GetMapping("/{accountId}/beneficiaries")
    @Operation(summary = "Get beneficiaries", description = "Get list of beneficiaries for an account")
    public ResponseEntity<List<BeneficiaryResponse>> getBeneficiaries(@PathVariable UUID accountId) {
        return ResponseEntity.ok(accountService.getBeneficiaries(accountId));
    }

    @PostMapping("/{accountId}/beneficiaries")
    @Operation(summary = "Add beneficiary", description = "Add a new beneficiary to an account")
    public ResponseEntity<BeneficiaryResponse> addBeneficiary(
            @PathVariable UUID accountId,
            @Valid @RequestBody AddBeneficiaryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accountService.addBeneficiary(accountId, request));
    }

    @DeleteMapping("/{accountId}/beneficiaries/{beneficiaryId}")
    @Operation(summary = "Remove beneficiary", description = "Remove a beneficiary from an account")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeBeneficiary(
            @PathVariable UUID accountId,
            @PathVariable UUID beneficiaryId) {
        accountService.removeBeneficiary(accountId, beneficiaryId);
    }
}
