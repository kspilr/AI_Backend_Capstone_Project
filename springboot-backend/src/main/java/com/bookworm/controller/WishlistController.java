package com.bookworm.controller;

import com.bookworm.dto.WishlistDTO;
import com.bookworm.entity.User;
import com.bookworm.service.WishlistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wishlist")
@Tag(name = "Wishlist", description = "User saved book wishlist")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @GetMapping
    @Operation(summary = "Get current user's wishlist")
    public ResponseEntity<List<WishlistDTO.WishlistResponse>> getWishlist(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(wishlistService.getWishlist(user));
    }

    @PostMapping("/book/{bookId}")
    @Operation(summary = "Add a book to wishlist")
    public ResponseEntity<WishlistDTO.WishlistResponse> addToWishlist(
            @AuthenticationPrincipal User user,
            @PathVariable Long bookId
    ) {
        return new ResponseEntity<>(wishlistService.addToWishlist(user, bookId), HttpStatus.CREATED);
    }

    @DeleteMapping("/book/{bookId}")
    @Operation(summary = "Remove a book from wishlist")
    public ResponseEntity<Void> removeFromWishlist(
            @AuthenticationPrincipal User user,
            @PathVariable Long bookId
    ) {
        wishlistService.removeFromWishlist(user, bookId);
        return ResponseEntity.noContent().build();
    }
}
