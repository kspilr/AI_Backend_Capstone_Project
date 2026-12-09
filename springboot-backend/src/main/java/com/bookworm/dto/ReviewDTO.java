package com.bookworm.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class ReviewDTO {

    public record ReviewCreateRequest(
            @NotNull(message = "Rating is required")
            @Min(value = 1, message = "Rating must be at least 1")
            @Max(value = 5, message = "Rating cannot exceed 5")
            Integer rating,

            @NotBlank(message = "Review text is required")
            String text
    ) {}

    public record ReviewResponse(
            Long id,
            Long bookId,
            String bookTitle,
            Long userId,
            String userName,
            Integer rating,
            String text,
            LocalDateTime createdAt
    ) {}
}
