package com.bookworm.dto;

import com.bookworm.entity.PaymentMethod;
import com.bookworm.entity.PaymentStatus;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class PaymentDTO {

    public record PaymentInitiateRequest(
            @NotNull(message = "Order ID is required")
            Long orderId,

            @NotNull(message = "Payment method is required")
            PaymentMethod method
    ) {}

    public record PaymentResponse(
            Long id,
            Long orderId,
            PaymentMethod method,
            PaymentStatus status,
            Double amount,
            Integer giftPointsRedeemed,
            String transactionRef,
            LocalDateTime initiatedAt,
            LocalDateTime completedAt
    ) {}
}
