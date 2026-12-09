package com.bookworm.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public class CartDTO {

    public record CartItemRequest(
            @NotNull(message = "Book ID is required")
            Long bookId,

            @NotNull(message = "Quantity is required")
            @Min(value = 1, message = "Quantity must be at least 1")
            Integer quantity
    ) {}

    public record CartItemUpdateRequest(
            @NotNull(message = "Quantity is required")
            @Min(value = 0, message = "Quantity cannot be negative")
            Integer quantity
    ) {}

    public record CartItemResponse(
            Long id,
            Long bookId,
            String bookTitle,
            String author,
            Double price,
            String coverImageUrl,
            Integer quantity,
            Double subtotal
    ) {}

    public record CartSummaryResponse(
            List<CartItemResponse> items,
            int totalItems,
            Double totalPrice
    ) {}
}
