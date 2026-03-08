package com.eshoppingzone.wallet.controller;

import com.eshoppingzone.wallet.dto.TopUpRequest;
import com.eshoppingzone.wallet.dto.TransactionResponse;
import com.eshoppingzone.wallet.dto.WalletResponse;
import com.eshoppingzone.wallet.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wallet")
@RequiredArgsConstructor
@Tag(name = "Wallet Management", description = "APIs for digital wallet management")
public class WalletController {

    private final WalletService walletService;

    @GetMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Get current user's wallet")
    public ResponseEntity<WalletResponse> getWallet(Authentication authentication) {
        return ResponseEntity.ok(walletService.getWallet(authentication.getName()));
    }

    @PostMapping("/topup")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Add funds to wallet")
    public ResponseEntity<WalletResponse> topUp(
            Authentication authentication,
            @Valid @RequestBody TopUpRequest request) {
        return ResponseEntity.ok(walletService.topUp(authentication.getName(), request));
    }

    @GetMapping("/transactions")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Get wallet transaction history")
    public ResponseEntity<List<TransactionResponse>> getTransactionHistory(Authentication authentication) {
        return ResponseEntity.ok(walletService.getTransactionHistory(authentication.getName()));
    }
}

