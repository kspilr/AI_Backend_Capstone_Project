package com.bookworm.service;

import com.bookworm.dto.ReviewDTO;
import com.bookworm.entity.Book;
import com.bookworm.entity.Review;
import com.bookworm.entity.User;
import com.bookworm.exception.BadRequestException;
import com.bookworm.exception.ResourceNotFoundException;
import com.bookworm.repository.BookRepository;
import com.bookworm.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookRepository bookRepository;

    public ReviewService(ReviewRepository reviewRepository, BookRepository bookRepository) {
        this.reviewRepository = reviewRepository;
        this.bookRepository = bookRepository;
    }

    public ReviewDTO.ReviewResponse createReview(User user, Long bookId, ReviewDTO.ReviewCreateRequest request) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book with ID " + bookId + " not found"));

        if (reviewRepository.existsByBookIdAndUserId(bookId, user.getId())) {
            throw new BadRequestException("You have already reviewed this book");
        }

        Review review = new Review(book, user, request.rating(), request.text().trim());
        review = reviewRepository.save(review);

        // Recalculate book average rating and review count
        List<Review> allReviews = reviewRepository.findByBookIdOrderByCreatedAtDesc(bookId);
        double avg = allReviews.stream().mapToInt(Review::getRating).average().orElse(0.0);
        book.setAvgRating(Math.round(avg * 10.0) / 10.0);
        book.setReviewsCount(allReviews.size());
        bookRepository.save(book);

        return new ReviewDTO.ReviewResponse(
                review.getId(),
                book.getId(),
                book.getTitle(),
                user.getId(),
                user.getName(),
                review.getRating(),
                review.getText(),
                review.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public List<ReviewDTO.ReviewResponse> getReviewsForBook(Long bookId) {
        if (!bookRepository.existsById(bookId)) {
            throw new ResourceNotFoundException("Book with ID " + bookId + " not found");
        }

        return reviewRepository.findByBookIdOrderByCreatedAtDesc(bookId).stream()
                .map(r -> new ReviewDTO.ReviewResponse(
                        r.getId(),
                        r.getBook().getId(),
                        r.getBook().getTitle(),
                        r.getUser().getId(),
                        r.getUser().getName(),
                        r.getRating(),
                        r.getText(),
                        r.getCreatedAt()
                ))
                .toList();
    }
}
