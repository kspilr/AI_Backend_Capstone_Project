package com.bookworm.dto;

import com.bookworm.entity.BookFormat;
import java.time.LocalDate;
import java.util.List;

public class BookDTO {

    public record BookSummaryResponse(
            Long id,
            String title,
            String author,
            Double price,
            BookFormat format,
            String language,
            String deliveryEstimate,
            String coverImageUrl,
            Double avgRating,
            Integer reviewsCount,
            Integer sellsCount,
            Long categoryId,
            String categoryName,
            Long brandId,
            String brandName
    ) {}

    public record BookDetailResponse(
            Long id,
            String title,
            String author,
            String authorBio,
            String description,
            Double price,
            BookFormat format,
            String language,
            Integer stock,
            String deliveryEstimate,
            String coverImageUrl,
            Double avgRating,
            Integer reviewsCount,
            Integer sellsCount,
            LocalDate publicationDate,
            Long categoryId,
            String categoryName,
            Long brandId,
            String brandName,
            List<ReviewDTO.ReviewResponse> reviews
    ) {}

    public record PageResponse<T>(
            List<T> content,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean last
    ) {}
}
