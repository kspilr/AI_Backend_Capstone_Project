package com.bookworm.service;

import com.bookworm.dto.PaymentDTO;
import com.bookworm.entity.*;
import com.bookworm.exception.BadRequestException;
import com.bookworm.exception.ResourceNotFoundException;
import com.bookworm.repository.OrderRepository;
import com.bookworm.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    public PaymentDTO.PaymentResponse initiatePayment(User user, PaymentDTO.PaymentInitiateRequest request) {
        Order order = orderRepository.findByIdAndUserId(request.orderId(), user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException("Cannot pay for a cancelled order");
        }

        if (paymentRepository.findByOrderId(order.getId()).isPresent()) {
            throw new BadRequestException("Payment has already been initiated for this order");
        }

        String transactionRef = "TXN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();

        Payment payment = new Payment(
                order,
                request.method(),
                order.getGrandTotal(),
                order.getGiftPointsRedeemed(),
                transactionRef
        );

        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);

        payment = paymentRepository.save(payment);

        return mapToPaymentResponse(payment);
    }

    @Transactional(readOnly = true)
    public PaymentDTO.PaymentResponse getPaymentStatus(User user, Long orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        Payment payment = paymentRepository.findByOrderId(order.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment record not found for this order"));

        return mapToPaymentResponse(payment);
    }

    private PaymentDTO.PaymentResponse mapToPaymentResponse(Payment payment) {
        return new PaymentDTO.PaymentResponse(
                payment.getId(),
                payment.getOrder().getId(),
                payment.getMethod(),
                payment.getStatus(),
                payment.getAmount(),
                payment.getGiftPointsRedeemed(),
                payment.getTransactionRef(),
                payment.getInitiatedAt(),
                payment.getCompletedAt()
        );
    }
}
