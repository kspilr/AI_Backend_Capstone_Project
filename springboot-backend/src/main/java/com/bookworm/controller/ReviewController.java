package com.bookworm.controller;

import com.bookworm.dto.ReviewDTO;
import com.bookworm.entity.User;
import com.bookworm.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@Tag(name = "Reviews", description = "Book reviews and customer ratings")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/book/{bookId}")
    @Operation(summary = "Submit a book review and rating (1-5 stars)")
    public ResponseEntity<ReviewDTO.ReviewResponse> createReview(
            @AuthenticationPrincipal User user,
            @PathVariable Long bookId,
            @Valid @RequestBody ReviewDTO.ReviewCreateRequest request
    ) {
        return new ResponseEntity<>(reviewService.createReview(user, bookId, request), HttpStatus.CREATED);
    }

    @GetMapping("/book/{bookId}")
    @Operation(summary = "List all customer reviews for a book")
    public ResponseEntity<List<ReviewDTO.ReviewResponse>> getReviews(@PathVariable Long bookId) {
        return ResponseEntity.ok(reviewService.getReviewsForBook(bookId));
    }
}
