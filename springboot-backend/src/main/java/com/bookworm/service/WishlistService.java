package com.bookworm.service;

import com.bookworm.dto.WishlistDTO;
import com.bookworm.entity.Book;
import com.bookworm.entity.User;
import com.bookworm.entity.Wishlist;
import com.bookworm.exception.ResourceNotFoundException;
import com.bookworm.repository.BookRepository;
import com.bookworm.repository.WishlistRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final BookRepository bookRepository;

    public WishlistService(WishlistRepository wishlistRepository, BookRepository bookRepository) {
        this.wishlistRepository = wishlistRepository;
        this.bookRepository = bookRepository;
    }

    @Transactional(readOnly = true)
    public List<WishlistDTO.WishlistResponse> getWishlist(User user) {
        return wishlistRepository.findByUserId(user.getId()).stream()
                .map(w -> new WishlistDTO.WishlistResponse(
                        w.getId(),
                        w.getBook().getId(),
                        w.getBook().getTitle(),
                        w.getBook().getAuthor(),
                        w.getBook().getPrice(),
                        w.getBook().getFormat(),
                        w.getBook().getCoverImageUrl(),
                        w.getBook().getAvgRating(),
                        w.getAddedAt()
                ))
                .toList();
    }

    public WishlistDTO.WishlistResponse addToWishlist(User user, Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book with ID " + bookId + " not found"));

        Wishlist item = wishlistRepository.findByUserIdAndBookId(user.getId(), book.getId())
                .orElseGet(() -> wishlistRepository.save(new Wishlist(user, book)));

        return new WishlistDTO.WishlistResponse(
                item.getId(),
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getPrice(),
                book.getFormat(),
                book.getCoverImageUrl(),
                book.getAvgRating(),
                item.getAddedAt()
        );
    }

    public void removeFromWishlist(User user, Long bookId) {
        wishlistRepository.deleteByUserIdAndBookId(user.getId(), bookId);
    }
}
