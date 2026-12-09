package com.bookworm.controller;

import com.bookworm.dto.CartDTO;
import com.bookworm.entity.User;
import com.bookworm.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@Tag(name = "Cart", description = "Shopping cart item management")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    @Operation(summary = "Get user's shopping cart")
    public ResponseEntity<CartDTO.CartSummaryResponse> getCart(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(cartService.getCart(user));
    }

    @PostMapping("/items")
    @Operation(summary = "Add a book to shopping cart")
    public ResponseEntity<CartDTO.CartItemResponse> addToCart(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CartDTO.CartItemRequest request
    ) {
        return new ResponseEntity<>(cartService.addToCart(user, request), HttpStatus.CREATED);
    }

    @PutMapping("/items/{itemId}")
    @Operation(summary = "Update quantity of a cart item (0 removes the item)")
    public ResponseEntity<CartDTO.CartItemResponse> updateCartItem(
            @AuthenticationPrincipal User user,
            @PathVariable Long itemId,
            @Valid @RequestBody CartDTO.CartItemUpdateRequest request
    ) {
        CartDTO.CartItemResponse response = cartService.updateCartItem(user, itemId, request.quantity());
        if (response == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/items/{itemId}")
    @Operation(summary = "Remove an item from cart")
    public ResponseEntity<Void> removeCartItem(
            @AuthenticationPrincipal User user,
            @PathVariable Long itemId
    ) {
        cartService.removeCartItem(user, itemId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    @Operation(summary = "Clear all items from cart")
    public ResponseEntity<Void> clearCart(@AuthenticationPrincipal User user) {
        cartService.clearCart(user);
        return ResponseEntity.noContent().build();
    }
}
