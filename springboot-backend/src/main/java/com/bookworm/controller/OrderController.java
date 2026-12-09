package com.bookworm.controller;

import com.bookworm.dto.OrderDTO;
import com.bookworm.entity.User;
import com.bookworm.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders", description = "Order checkout, history, 48h cancellation, and buy-again reordering")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/checkout")
    @Operation(summary = "Checkout active cart into an order with coupons and gift points")
    public ResponseEntity<OrderDTO.OrderResponse> checkout(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody OrderDTO.CheckoutRequest request
    ) {
        return new ResponseEntity<>(orderService.checkout(user, request), HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Get user's order history")
    public ResponseEntity<List<OrderDTO.OrderResponse>> getOrders(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(orderService.getUserOrders(user));
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Get order details by ID")
    public ResponseEntity<OrderDTO.OrderResponse> getOrderById(
            @AuthenticationPrincipal User user,
            @PathVariable Long orderId
    ) {
        return ResponseEntity.ok(orderService.getOrderById(user, orderId));
    }

    @PostMapping("/{orderId}/cancel")
    @Operation(summary = "Cancel order within 48-hour window and refund gift points")
    public ResponseEntity<OrderDTO.OrderResponse> cancelOrder(
            @AuthenticationPrincipal User user,
            @PathVariable Long orderId
    ) {
        return ResponseEntity.ok(orderService.cancelOrder(user, orderId));
    }

    @PostMapping("/{orderId}/buy-again")
    @Operation(summary = "Add items from a previous order back into the shopping cart")
    public ResponseEntity<Void> buyAgain(
            @AuthenticationPrincipal User user,
            @PathVariable Long orderId
    ) {
        orderService.buyAgain(user, orderId);
        return ResponseEntity.ok().build();
    }
}
