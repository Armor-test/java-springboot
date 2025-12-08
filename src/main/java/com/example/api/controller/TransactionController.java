package com.example.api.controller;

import com.example.api.dto.*;
import com.example.api.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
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
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Transaction processing operations")
@SecurityRequirement(name = "bearerAuth")
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping
    @Operation(summary = "Get all transactions", description = "Retrieve all transactions with filters")
    public ResponseEntity<Page<TransactionResponse>> getAllTransactions(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            Pageable pageable) {
        return ResponseEntity.ok(transactionService.getAllTransactions(type, status, startDate, endDate, pageable));
    }

    @GetMapping("/{transactionId}")
    @Operation(summary = "Get transaction by ID", description = "Retrieve a specific transaction")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Transaction found"),
        @ApiResponse(responseCode = "404", description = "Transaction not found")
    })
    public ResponseEntity<TransactionResponse> getTransactionById(@PathVariable UUID transactionId) {
        return ResponseEntity.ok(transactionService.getTransactionById(transactionId));
    }

    @PostMapping("/transfer")
    @Operation(summary = "Internal transfer", description = "Transfer funds between accounts")
    @ApiResponse(responseCode = "201", description = "Transfer completed")
    public ResponseEntity<TransactionResponse> internalTransfer(
            @Valid @RequestBody InternalTransferRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transactionService.internalTransfer(request));
    }

    @PostMapping("/external-transfer")
    @Operation(summary = "External transfer", description = "Transfer funds to external bank")
    public ResponseEntity<TransactionResponse> externalTransfer(
            @Valid @RequestBody ExternalTransferRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transactionService.externalTransfer(request));
    }

    @PostMapping("/deposit")
    @Operation(summary = "Deposit funds", description = "Deposit funds to an account")
    @PreAuthorize("hasRole('TELLER') or hasRole('ADMIN')")
    public ResponseEntity<TransactionResponse> deposit(
            @Valid @RequestBody DepositRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transactionService.deposit(request));
    }

    @PostMapping("/withdraw")
    @Operation(summary = "Withdraw funds", description = "Withdraw funds from an account")
    @PreAuthorize("hasRole('TELLER') or hasRole('ADMIN')")
    public ResponseEntity<TransactionResponse> withdraw(
            @Valid @RequestBody WithdrawRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transactionService.withdraw(request));
    }

    @PostMapping("/batch")
    @Operation(summary = "Batch transactions", description = "Process multiple transactions in batch")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OPERATIONS')")
    public ResponseEntity<BatchTransactionResponse> batchTransactions(
            @Valid @RequestBody BatchTransactionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transactionService.processBatch(request));
    }

    @PostMapping("/{transactionId}/reverse")
    @Operation(summary = "Reverse transaction", description = "Reverse a completed transaction")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OPERATIONS')")
    public ResponseEntity<TransactionResponse> reverseTransaction(
            @PathVariable UUID transactionId,
            @Valid @RequestBody ReverseTransactionRequest request) {
        return ResponseEntity.ok(transactionService.reverseTransaction(transactionId, request));
    }

    @GetMapping("/{transactionId}/receipt")
    @Operation(summary = "Get transaction receipt", description = "Get receipt for a transaction")
    public ResponseEntity<TransactionReceiptResponse> getTransactionReceipt(
            @PathVariable UUID transactionId) {
        return ResponseEntity.ok(transactionService.getReceipt(transactionId));
    }

    @PostMapping("/scheduled")
    @Operation(summary = "Schedule transaction", description = "Schedule a future transaction")
    public ResponseEntity<ScheduledTransactionResponse> scheduleTransaction(
            @Valid @RequestBody ScheduleTransactionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transactionService.scheduleTransaction(request));
    }

    @GetMapping("/scheduled")
    @Operation(summary = "Get scheduled transactions", description = "Get all scheduled transactions")
    public ResponseEntity<Page<ScheduledTransactionResponse>> getScheduledTransactions(Pageable pageable) {
        return ResponseEntity.ok(transactionService.getScheduledTransactions(pageable));
    }

    @DeleteMapping("/scheduled/{scheduleId}")
    @Operation(summary = "Cancel scheduled transaction", description = "Cancel a scheduled transaction")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelScheduledTransaction(@PathVariable UUID scheduleId) {
        transactionService.cancelScheduledTransaction(scheduleId);
    }

    @PostMapping("/recurring")
    @Operation(summary = "Create recurring transaction", description = "Set up a recurring transaction")
    public ResponseEntity<RecurringTransactionResponse> createRecurringTransaction(
            @Valid @RequestBody CreateRecurringTransactionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transactionService.createRecurringTransaction(request));
    }

    @GetMapping("/recurring")
    @Operation(summary = "Get recurring transactions", description = "Get all recurring transactions")
    public ResponseEntity<List<RecurringTransactionResponse>> getRecurringTransactions() {
        return ResponseEntity.ok(transactionService.getRecurringTransactions());
    }

    @PutMapping("/recurring/{recurringId}")
    @Operation(summary = "Update recurring transaction", description = "Update a recurring transaction")
    public ResponseEntity<RecurringTransactionResponse> updateRecurringTransaction(
            @PathVariable UUID recurringId,
            @Valid @RequestBody UpdateRecurringTransactionRequest request) {
        return ResponseEntity.ok(transactionService.updateRecurringTransaction(recurringId, request));
    }

    @DeleteMapping("/recurring/{recurringId}")
    @Operation(summary = "Delete recurring transaction", description = "Delete a recurring transaction")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRecurringTransaction(@PathVariable UUID recurringId) {
        transactionService.deleteRecurringTransaction(recurringId);
    }

    @GetMapping("/search")
    @Operation(summary = "Search transactions", description = "Search transactions by various criteria")
    public ResponseEntity<Page<TransactionResponse>> searchTransactions(
            @RequestParam(required = false) String reference,
            @RequestParam(required = false) Double minAmount,
            @RequestParam(required = false) Double maxAmount,
            @RequestParam(required = false) UUID accountId,
            Pageable pageable) {
        return ResponseEntity.ok(transactionService.searchTransactions(reference, minAmount, maxAmount, accountId, pageable));
    }
}
