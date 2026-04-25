package com.booknest.wallet.controller;

import com.booknest.wallet.dto.*;
import com.booknest.wallet.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/wallet")
@RequiredArgsConstructor
@Tag(name = "Wallet", description = "Wallet management APIs")
public class WalletController {

    private final WalletService walletService;

    @PostMapping("/{userId}")
    @Operation(summary = "Create wallet for user")
    public ResponseEntity<WalletDTO> createWallet(@PathVariable Long userId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(walletService.createWallet(userId));
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get wallet details")
    public ResponseEntity<WalletDTO> getWallet(@PathVariable Long userId) {
        return ResponseEntity.ok(walletService.getWallet(userId));
    }

    @PostMapping("/{userId}/deposit")
    @Operation(summary = "Add money to wallet")
    public ResponseEntity<WalletDTO> deposit(@PathVariable Long userId,
                                              @Valid @RequestBody AddMoneyRequest request) {
        return ResponseEntity.ok(walletService.deposit(userId, request));
    }

    @PostMapping("/{userId}/deduct")
    @Operation(summary = "Deduct money from wallet")
    public ResponseEntity<WalletDTO> deduct(@PathVariable Long userId,
                                             @Valid @RequestBody DeductRequest request) {
        return ResponseEntity.ok(walletService.deduct(userId, request));
    }

    @GetMapping("/{userId}/statements")
    @Operation(summary = "Get transaction history")
    public ResponseEntity<List<StatementDTO>> getStatements(@PathVariable Long userId) {
        return ResponseEntity.ok(walletService.getStatements(userId));
    }
}
