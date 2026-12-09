package com.bookworm.service;

import com.bookworm.dto.BookDTO;
import com.bookworm.dto.BrandDTO;
import com.bookworm.dto.CategoryDTO;
import com.bookworm.dto.ReviewDTO;
import com.bookworm.entity.Book;
import com.bookworm.entity.BookFormat;
import com.bookworm.entity.User;
import com.bookworm.exception.ResourceNotFoundException;
import com.bookworm.repository.BookRepository;
import com.bookworm.repository.BrandRepository;
import com.bookworm.repository.CategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CatalogService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;

    public CatalogService(BookRepository bookRepository, CategoryRepository categoryRepository, BrandRepository brandRepository) {
        this.bookRepository = bookRepository;
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
    }

    public List<CategoryDTO.CategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(c -> new CategoryDTO.CategoryResponse(c.getId(), c.getName(), c.getDescription()))
                .toList();
    }

    public List<BrandDTO.BrandResponse> getAllBrands() {
        return brandRepository.findAll().stream()
                .map(b -> new BrandDTO.BrandResponse(b.getId(), b.getName(), b.getDescription()))
                .toList();
    }

    public BookDTO.PageResponse<BookDTO.BookSummaryResponse> searchBooks(
            Long categoryId,
            Long brandId,
            BookFormat format,
            String query,
            int page,
            int size,
            String sortBy,
            String sortDirection
    ) {
        Sort sort = Sort.by(Sort.Direction.fromString(sortDirection.equalsIgnoreCase("desc") ? "DESC" : "ASC"), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Book> bookPage = bookRepository.searchCatalog(categoryId, brandId, format, query, pageable);

        List<BookDTO.BookSummaryResponse> summaries = bookPage.getContent().stream()
                .map(this::mapToSummary)
                .toList();

        return new BookDTO.PageResponse<>(
                summaries,
                bookPage.getNumber(),
                bookPage.getSize(),
                bookPage.getTotalElements(),
                bookPage.getTotalPages(),
                bookPage.isLast()
        );
    }

    public BookDTO.BookDetailResponse getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book with ID " + id + " not found"));

        List<ReviewDTO.ReviewResponse> reviewResponses = book.getReviews().stream()
                .map(r -> new ReviewDTO.ReviewResponse(
                        r.getId(),
                        book.getId(),
                        book.getTitle(),
                        r.getUser().getId(),
                        r.getUser().getName(),
                        r.getRating(),
                        r.getText(),
                        r.getCreatedAt()
                ))
                .toList();

        return new BookDTO.BookDetailResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getAuthorBio(),
                book.getDescription(),
                book.getPrice(),
                book.getFormat(),
                book.getLanguage(),
                book.getStock(),
                book.getDeliveryEstimate(),
                book.getCoverImageUrl(),
                book.getAvgRating(),
                book.getReviewsCount(),
                book.getSellsCount(),
                book.getPublicationDate(),
                book.getCategory().getId(),
                book.getCategory().getName(),
                book.getBrand() != null ? book.getBrand().getId() : null,
                book.getBrand() != null ? book.getBrand().getName() : null,
                reviewResponses
        );
    }

    public List<BookDTO.BookSummaryResponse> getBestsellers() {
        return bookRepository.findTop10ByOrderBySellsCountDesc().stream()
                .map(this::mapToSummary)
                .toList();
    }

    public List<BookDTO.BookSummaryResponse> getNewLaunches() {
        return bookRepository.findTop10ByOrderByPublicationDateDesc().stream()
                .map(this::mapToSummary)
                .toList();
    }

    public List<BookDTO.BookSummaryResponse> getRecommendedBooks(User user) {
        if (user != null) {
            List<Book> ordered = bookRepository.findBooksOrderedByUser(user.getId());
            if (!ordered.isEmpty()) {
                Long preferredCategoryId = ordered.get(0).getCategory().getId();
                List<Book> categoryRecommendations = bookRepository.findTop6ByCategoryIdAndIdNot(preferredCategoryId, ordered.get(0).getId());
                if (!categoryRecommendations.isEmpty()) {
                    return categoryRecommendations.stream().map(this::mapToSummary).toList();
                }
            }
        }
        return bookRepository.findTop10ByAvgRatingGreaterThanEqualOrderByAvgRatingDesc(4.0).stream()
                .map(this::mapToSummary)
                .toList();
    }

    public List<BookDTO.BookSummaryResponse> getRelatedBooks(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book with ID " + bookId + " not found"));
        return bookRepository.findTop6ByCategoryIdAndIdNot(book.getCategory().getId(), bookId).stream()
                .map(this::mapToSummary)
                .toList();
    }

    private BookDTO.BookSummaryResponse mapToSummary(Book book) {
        return new BookDTO.BookSummaryResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getPrice(),
                book.getFormat(),
                book.getLanguage(),
                book.getDeliveryEstimate(),
                book.getCoverImageUrl(),
                book.getAvgRating(),
                book.getReviewsCount(),
                book.getSellsCount(),
                book.getCategory().getId(),
                book.getCategory().getName(),
                book.getBrand() != null ? book.getBrand().getId() : null,
                book.getBrand() != null ? book.getBrand().getName() : null
        );
    }
}
