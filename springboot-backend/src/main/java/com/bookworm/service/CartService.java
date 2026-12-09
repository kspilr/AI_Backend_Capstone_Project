package com.bookworm.service;

import com.bookworm.dto.CartDTO;
import com.bookworm.entity.Book;
import com.bookworm.entity.CartItem;
import com.bookworm.entity.User;
import com.bookworm.exception.BadRequestException;
import com.bookworm.exception.ResourceNotFoundException;
import com.bookworm.repository.BookRepository;
import com.bookworm.repository.CartItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final BookRepository bookRepository;

    public CartService(CartItemRepository cartItemRepository, BookRepository bookRepository) {
        this.cartItemRepository = cartItemRepository;
        this.bookRepository = bookRepository;
    }

    @Transactional(readOnly = true)
    public CartDTO.CartSummaryResponse getCart(User user) {
        List<CartItem> items = cartItemRepository.findByUserId(user.getId());

        List<CartDTO.CartItemResponse> itemResponses = items.stream()
                .map(this::mapToItemResponse)
                .toList();

        int totalCount = itemResponses.stream().mapToInt(CartDTO.CartItemResponse::quantity).sum();
        double totalPrice = itemResponses.stream().mapToDouble(CartDTO.CartItemResponse::subtotal).sum();

        return new CartDTO.CartSummaryResponse(itemResponses, totalCount, Math.round(totalPrice * 100.0) / 100.0);
    }

    public CartDTO.CartItemResponse addToCart(User user, CartDTO.CartItemRequest request) {
        Book book = bookRepository.findById(request.bookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book with ID " + request.bookId() + " not found"));

        if (book.getStock() < request.quantity()) {
            throw new BadRequestException("Requested quantity exceeds available stock (" + book.getStock() + ")");
        }

        CartItem cartItem = cartItemRepository.findByUserIdAndBookId(user.getId(), book.getId())
                .orElse(new CartItem(user, book, 0));

        cartItem.setQuantity(cartItem.getQuantity() + request.quantity());
        cartItem = cartItemRepository.save(cartItem);

        return mapToItemResponse(cartItem);
    }

    public CartDTO.CartItemResponse updateCartItem(User user, Long cartItemId, int newQuantity) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .filter(i -> i.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

        if (newQuantity <= 0) {
            cartItemRepository.delete(item);
            return null;
        }

        if (item.getBook().getStock() < newQuantity) {
            throw new BadRequestException("Requested quantity exceeds stock (" + item.getBook().getStock() + ")");
        }

        item.setQuantity(newQuantity);
        item = cartItemRepository.save(item);
        return mapToItemResponse(item);
    }

    public void removeCartItem(User user, Long cartItemId) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .filter(i -> i.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

        cartItemRepository.delete(item);
    }

    public void clearCart(User user) {
        cartItemRepository.deleteByUserId(user.getId());
    }

    private CartDTO.CartItemResponse mapToItemResponse(CartItem item) {
        double subtotal = Math.round(item.getBook().getPrice() * item.getQuantity() * 100.0) / 100.0;
        return new CartDTO.CartItemResponse(
                item.getId(),
                item.getBook().getId(),
                item.getBook().getTitle(),
                item.getBook().getAuthor(),
                item.getBook().getPrice(),
                item.getBook().getCoverImageUrl(),
                item.getQuantity(),
                subtotal
        );
    }
}
