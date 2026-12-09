package com.bookworm.dto;

import com.bookworm.entity.BookFormat;
import java.time.LocalDateTime;

public class WishlistDTO {

    public record WishlistResponse(
            Long id,
            Long bookId,
            String title,
            String author,
            Double price,
            BookFormat format,
            String coverImageUrl,
            Double avgRating,
            LocalDateTime addedAt
    ) {}
}
