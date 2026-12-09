package com.bookworm.service;

import com.bookworm.dto.OrderDTO;
import com.bookworm.entity.*;
import com.bookworm.exception.BadRequestException;
import com.bookworm.exception.ResourceNotFoundException;
import com.bookworm.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class OrderService {

    @Value("${bookworm.tax-rate:0.12}")
    private double taxRate;

    @Value("${bookworm.free-delivery-threshold:500.0}")
    private double freeDeliveryThreshold;

    @Value("${bookworm.delivery-charge:40.0}")
    private double standardDeliveryCharge;

    @Value("${bookworm.gift-point-value:1.0}")
    private double giftPointValue;

    @Value("${bookworm.cancellation-window-hours:48}")
    private int cancelWindowHours;

    private final OrderRepository orderRepository;
    private final AddressRepository addressRepository;
    private final CartItemRepository cartItemRepository;
    private final CouponRepository couponRepository;
    private final UserRepository userRepository;
    private final GiftPointsTransactionRepository walletTxRepository;

    public OrderService(
            OrderRepository orderRepository,
            AddressRepository addressRepository,
            CartItemRepository cartItemRepository,
            CouponRepository couponRepository,
            UserRepository userRepository,
            GiftPointsTransactionRepository walletTxRepository
    ) {
        this.orderRepository = orderRepository;
        this.addressRepository = addressRepository;
        this.cartItemRepository = cartItemRepository;
        this.couponRepository = couponRepository;
        this.userRepository = userRepository;
        this.walletTxRepository = walletTxRepository;
    }

    public OrderDTO.OrderResponse checkout(User user, OrderDTO.CheckoutRequest request) {
        Address address = addressRepository.findByIdAndUserId(request.addressId(), user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Delivery address not found"));

        List<CartItem> cartItems = cartItemRepository.findByUserId(user.getId());
        if (cartItems.isEmpty()) {
            throw new BadRequestException("Shopping cart is empty");
        }

        double priceTotal = 0.0;
        for (CartItem item : cartItems) {
            priceTotal += item.getBook().getPrice() * item.getQuantity();
        }

        double discount = 0.0;
        if (request.couponCode() != null && !request.couponCode().isBlank()) {
            Coupon coupon = couponRepository.findByCodeAndIsActiveTrue(request.couponCode().trim().toUpperCase())
                    .orElseThrow(() -> new BadRequestException("Invalid or inactive coupon code"));

            if (coupon.getValidTill().isBefore(LocalDateTime.now())) {
                throw new BadRequestException("Coupon code has expired");
            }

            discount += (priceTotal * (coupon.getDiscountPercent() / 100.0));
        }

        int pointsToRedeem = request.giftPointsToRedeem() != null ? request.giftPointsToRedeem() : 0;
        if (pointsToRedeem < 0) {
            throw new BadRequestException("Gift points cannot be negative");
        }
        if (pointsToRedeem > user.getGiftPoints()) {
            throw new BadRequestException("Insufficient gift points balance (Available: " + user.getGiftPoints() + ")");
        }

        discount += (pointsToRedeem * giftPointValue);

        double tax = Math.round(priceTotal * taxRate * 100.0) / 100.0;
        double deliveryCharge = (priceTotal >= freeDeliveryThreshold) ? 0.0 : standardDeliveryCharge;
        double grandTotal = Math.max(0.0, Math.round((priceTotal + tax + deliveryCharge - discount) * 100.0) / 100.0);

        LocalDateTime now = LocalDateTime.now();
        Order order = new Order();
        order.setUser(user);
        order.setAddress(address);
        order.setStatus(OrderStatus.PLACED);
        order.setPriceTotal(Math.round(priceTotal * 100.0) / 100.0);
        order.setTax(tax);
        order.setDeliveryCharge(deliveryCharge);
        order.setDiscount(Math.round(discount * 100.0) / 100.0);
        order.setGiftPointsRedeemed(pointsToRedeem);
        order.setGrandTotal(grandTotal);
        order.setCouponCode(request.couponCode());
        order.setPlacedAt(now);
        order.setCancelWindowExpiresAt(now.plusHours(cancelWindowHours));

        order = orderRepository.save(order);

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem ci : cartItems) {
            OrderItem oi = new OrderItem(order, ci.getBook(), ci.getQuantity(), ci.getBook().getPrice());
            orderItems.add(oi);
            ci.getBook().setSellsCount(ci.getBook().getSellsCount() + ci.getQuantity());
            ci.getBook().setStock(Math.max(0, ci.getBook().getStock() - ci.getQuantity()));
        }
        order.setItems(orderItems);

        // Deduct redeemed gift points and log transaction
        if (pointsToRedeem > 0) {
            user.setGiftPoints(user.getGiftPoints() - pointsToRedeem);
            userRepository.save(user);
            walletTxRepository.save(new GiftPointsTransaction(user, -pointsToRedeem, "Redeemed on Order #" + order.getId()));
        }

        // Clear active cart
        cartItemRepository.deleteByUserId(user.getId());

        return mapToOrderResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderDTO.OrderResponse> getUserOrders(User user) {
        return orderRepository.findByUserIdOrderByPlacedAtDesc(user.getId()).stream()
                .map(this::mapToOrderResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderDTO.OrderResponse getOrderById(User user, Long orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        return mapToOrderResponse(order);
    }

    public OrderDTO.OrderResponse cancelOrder(User user, Long orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException("Order is already cancelled");
        }

        if (LocalDateTime.now().isAfter(order.getCancelWindowExpiresAt())) {
            throw new BadRequestException("Cancellation window of 48 hours has expired for this order");
        }

        order.setStatus(OrderStatus.CANCELLED);

        // Refund gift points if any were redeemed
        if (order.getGiftPointsRedeemed() > 0) {
            user.setGiftPoints(user.getGiftPoints() + order.getGiftPointsRedeemed());
            userRepository.save(user);
            walletTxRepository.save(new GiftPointsTransaction(user, order.getGiftPointsRedeemed(), "Refunded from Cancelled Order #" + order.getId()));
        }

        // Restock items
        for (OrderItem oi : order.getItems()) {
            oi.getBook().setStock(oi.getBook().getStock() + oi.getQuantity());
            oi.getBook().setSellsCount(Math.max(0, oi.getBook().getSellsCount() - oi.getQuantity()));
        }

        order = orderRepository.save(order);
        return mapToOrderResponse(order);
    }

    public List<CartItem> buyAgain(User user, Long orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        List<CartItem> added = new ArrayList<>();
        for (OrderItem item : order.getItems()) {
            CartItem cartItem = cartItemRepository.findByUserIdAndBookId(user.getId(), item.getBook().getId())
                    .orElse(new CartItem(user, item.getBook(), 0));

            cartItem.setQuantity(cartItem.getQuantity() + item.getQuantity());
            cartItem = cartItemRepository.save(cartItem);
            added.add(cartItem);
        }
        return added;
    }

    private OrderDTO.OrderResponse mapToOrderResponse(Order order) {
        List<OrderDTO.OrderItemResponse> itemResponses = order.getItems().stream()
                .map(oi -> new OrderDTO.OrderItemResponse(
                        oi.getId(),
                        oi.getBook().getId(),
                        oi.getBook().getTitle(),
                        oi.getBook().getAuthor(),
                        oi.getBook().getCoverImageUrl(),
                        oi.getQuantity(),
                        oi.getPriceAtPurchase(),
                        Math.round(oi.getPriceAtPurchase() * oi.getQuantity() * 100.0) / 100.0
                ))
                .toList();

        String addressSummary = order.getAddress().getFullName() + ", " +
                                order.getAddress().getStreet() + ", " +
                                order.getAddress().getCity() + ", " +
                                order.getAddress().getState() + " - " +
                                order.getAddress().getZipCode();

        boolean isCancellable = order.getStatus() != OrderStatus.CANCELLED &&
                                LocalDateTime.now().isBefore(order.getCancelWindowExpiresAt());

        return new OrderDTO.OrderResponse(
                order.getId(),
                order.getUser().getId(),
                order.getAddress().getId(),
                addressSummary,
                order.getStatus(),
                order.getPriceTotal(),
                order.getTax(),
                order.getDeliveryCharge(),
                order.getDiscount(),
                order.getGiftPointsRedeemed(),
                order.getGrandTotal(),
                order.getCouponCode(),
                order.getPlacedAt(),
                order.getCancelWindowExpiresAt(),
                isCancellable,
                itemResponses
        );
    }
}
