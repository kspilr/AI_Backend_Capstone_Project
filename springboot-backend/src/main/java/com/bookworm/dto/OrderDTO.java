package com.bookworm.dto;

import com.bookworm.entity.OrderStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDTO {

    public record CheckoutRequest(
            @NotNull(message = "Address ID is required")
            Long addressId,

            @Min(value = 0, message = "Gift points to redeem cannot be negative")
            Integer giftPointsToRedeem,

            String couponCode
    ) {}

    public record OrderItemResponse(
            Long id,
            Long bookId,
            String bookTitle,
            String author,
            String coverImageUrl,
            Integer quantity,
            Double priceAtPurchase,
            Double subtotal
    ) {}

    public record OrderResponse(
            Long id,
            Long userId,
            Long addressId,
            String deliveryAddressSummary,
            OrderStatus status,
            Double priceTotal,
            Double tax,
            Double deliveryCharge,
            Double discount,
            Integer giftPointsRedeemed,
            Double grandTotal,
            String couponCode,
            LocalDateTime placedAt,
            LocalDateTime cancelWindowExpiresAt,
            boolean isCancellable,
            List<OrderItemResponse> items
    ) {}
}
