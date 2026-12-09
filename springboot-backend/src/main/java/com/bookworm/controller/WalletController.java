package com.bookworm.controller;

import com.bookworm.dto.WalletDTO;
import com.bookworm.entity.User;
import com.bookworm.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/wallet")
@Tag(name = "Wallet", description = "Gift points balance and transaction redemption history")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping
    @Operation(summary = "Get current gift points balance and redemption history")
    public ResponseEntity<WalletDTO.WalletResponse> getWallet(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(walletService.getWalletDetails(user));
    }
}
