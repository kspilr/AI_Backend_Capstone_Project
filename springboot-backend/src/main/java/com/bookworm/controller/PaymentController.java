package com.bookworm.controller;

import com.bookworm.dto.PaymentDTO;
import com.bookworm.entity.User;
import com.bookworm.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payments", description = "Payment initiation and verification")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/initiate")
    @Operation(summary = "Initiate and confirm payment for an order")
    public ResponseEntity<PaymentDTO.PaymentResponse> initiatePayment(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody PaymentDTO.PaymentInitiateRequest request
    ) {
        return new ResponseEntity<>(paymentService.initiatePayment(user, request), HttpStatus.CREATED);
    }

    @GetMapping("/order/{orderId}")
    @Operation(summary = "Get payment status for an order")
    public ResponseEntity<PaymentDTO.PaymentResponse> getPaymentStatus(
            @AuthenticationPrincipal User user,
            @PathVariable Long orderId
    ) {
        return ResponseEntity.ok(paymentService.getPaymentStatus(user, orderId));
    }
}
