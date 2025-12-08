package com.example.api.controller;

import com.example.api.dto.*;
import com.example.api.service.CardService;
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
@RequestMapping("/api/v1/cards")
@RequiredArgsConstructor
@Tag(name = "Cards", description = "Card management operations")
@SecurityRequirement(name = "bearerAuth")
public class CardController {

    private final CardService cardService;

    @GetMapping
    @Operation(summary = "Get all cards", description = "Retrieve all cards for current user")
    public ResponseEntity<List<CardResponse>> getAllCards() {
        return ResponseEntity.ok(cardService.getAllCards());
    }

    @GetMapping("/{cardId}")
    @Operation(summary = "Get card by ID", description = "Retrieve a specific card")
    public ResponseEntity<CardResponse> getCardById(@PathVariable UUID cardId) {
        return ResponseEntity.ok(cardService.getCardById(cardId));
    }

    @PostMapping("/apply")
    @Operation(summary = "Apply for card", description = "Apply for a new card")
    @ApiResponse(responseCode = "201", description = "Card application submitted")
    public ResponseEntity<CardApplicationResponse> applyForCard(
            @Valid @RequestBody CardApplicationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cardService.applyForCard(request));
    }

    @PostMapping("/{cardId}/activate")
    @Operation(summary = "Activate card", description = "Activate a new card")
    public ResponseEntity<CardResponse> activateCard(
            @PathVariable UUID cardId,
            @Valid @RequestBody ActivateCardRequest request) {
        return ResponseEntity.ok(cardService.activateCard(cardId, request));
    }

    @PostMapping("/{cardId}/block")
    @Operation(summary = "Block card", description = "Temporarily block a card")
    public ResponseEntity<CardResponse> blockCard(
            @PathVariable UUID cardId,
            @Valid @RequestBody BlockCardRequest request) {
        return ResponseEntity.ok(cardService.blockCard(cardId, request));
    }

    @PostMapping("/{cardId}/unblock")
    @Operation(summary = "Unblock card", description = "Unblock a blocked card")
    public ResponseEntity<CardResponse> unblockCard(@PathVariable UUID cardId) {
        return ResponseEntity.ok(cardService.unblockCard(cardId));
    }

    @PostMapping("/{cardId}/replace")
    @Operation(summary = "Replace card", description = "Request card replacement")
    public ResponseEntity<CardResponse> replaceCard(
            @PathVariable UUID cardId,
            @Valid @RequestBody ReplaceCardRequest request) {
        return ResponseEntity.ok(cardService.replaceCard(cardId, request));
    }

    @PostMapping("/{cardId}/pin/reset")
    @Operation(summary = "Reset PIN", description = "Reset card PIN")
    public ResponseEntity<Void> resetPin(
            @PathVariable UUID cardId,
            @Valid @RequestBody ResetPinRequest request) {
        cardService.resetPin(cardId, request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{cardId}/pin/change")
    @Operation(summary = "Change PIN", description = "Change card PIN")
    public ResponseEntity<Void> changePin(
            @PathVariable UUID cardId,
            @Valid @RequestBody ChangePinRequest request) {
        cardService.changePin(cardId, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{cardId}/transactions")
    @Operation(summary = "Get card transactions", description = "Get transactions for a card")
    public ResponseEntity<Page<CardTransactionResponse>> getCardTransactions(
            @PathVariable UUID cardId,
            Pageable pageable) {
        return ResponseEntity.ok(cardService.getCardTransactions(cardId, pageable));
    }

    @PutMapping("/{cardId}/limits")
    @Operation(summary = "Update card limits", description = "Update card spending limits")
    public ResponseEntity<CardResponse> updateCardLimits(
            @PathVariable UUID cardId,
            @Valid @RequestBody UpdateCardLimitsRequest request) {
        return ResponseEntity.ok(cardService.updateCardLimits(cardId, request));
    }

    @GetMapping("/{cardId}/limits")
    @Operation(summary = "Get card limits", description = "Get current card limits")
    public ResponseEntity<CardLimitsResponse> getCardLimits(@PathVariable UUID cardId) {
        return ResponseEntity.ok(cardService.getCardLimits(cardId));
    }

    @PostMapping("/{cardId}/controls")
    @Operation(summary = "Update card controls", description = "Update card security controls")
    public ResponseEntity<CardControlsResponse> updateCardControls(
            @PathVariable UUID cardId,
            @Valid @RequestBody UpdateCardControlsRequest request) {
        return ResponseEntity.ok(cardService.updateCardControls(cardId, request));
    }

    @GetMapping("/{cardId}/controls")
    @Operation(summary = "Get card controls", description = "Get card security controls")
    public ResponseEntity<CardControlsResponse> getCardControls(@PathVariable UUID cardId) {
        return ResponseEntity.ok(cardService.getCardControls(cardId));
    }

    @GetMapping("/{cardId}/statement")
    @Operation(summary = "Get card statement", description = "Get credit card statement")
    public ResponseEntity<CardStatementResponse> getCardStatement(
            @PathVariable UUID cardId,
            @RequestParam(required = false) String month,
            @RequestParam(required = false) String year) {
        return ResponseEntity.ok(cardService.getCardStatement(cardId, month, year));
    }

    @PostMapping("/{cardId}/pay")
    @Operation(summary = "Pay card balance", description = "Make payment towards card balance")
    public ResponseEntity<CardPaymentResponse> payCardBalance(
            @PathVariable UUID cardId,
            @Valid @RequestBody CardPaymentRequest request) {
        return ResponseEntity.ok(cardService.payCardBalance(cardId, request));
    }

    @PostMapping("/{cardId}/dispute")
    @Operation(summary = "Dispute transaction", description = "Dispute a card transaction")
    public ResponseEntity<DisputeResponse> disputeTransaction(
            @PathVariable UUID cardId,
            @Valid @RequestBody DisputeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cardService.disputeTransaction(cardId, request));
    }

    @GetMapping("/{cardId}/disputes")
    @Operation(summary = "Get disputes", description = "Get card disputes")
    public ResponseEntity<List<DisputeResponse>> getDisputes(@PathVariable UUID cardId) {
        return ResponseEntity.ok(cardService.getDisputes(cardId));
    }

    @GetMapping("/products")
    @Operation(summary = "Get card products", description = "Get available card products")
    public ResponseEntity<List<CardProductResponse>> getCardProducts() {
        return ResponseEntity.ok(cardService.getCardProducts());
    }

    @PostMapping("/{cardId}/rewards/redeem")
    @Operation(summary = "Redeem rewards", description = "Redeem card rewards points")
    public ResponseEntity<RewardsRedemptionResponse> redeemRewards(
            @PathVariable UUID cardId,
            @Valid @RequestBody RedeemRewardsRequest request) {
        return ResponseEntity.ok(cardService.redeemRewards(cardId, request));
    }

    @GetMapping("/{cardId}/rewards")
    @Operation(summary = "Get rewards", description = "Get card rewards balance and history")
    public ResponseEntity<RewardsResponse> getRewards(@PathVariable UUID cardId) {
        return ResponseEntity.ok(cardService.getRewards(cardId));
    }
}
