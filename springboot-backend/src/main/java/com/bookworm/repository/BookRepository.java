package com.bookworm.repository;

import com.bookworm.entity.Book;
import com.bookworm.entity.BookFormat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    @Query("SELECT b FROM Book b WHERE " +
           "(:categoryId IS NULL OR b.category.id = :categoryId) AND " +
           "(:brandId IS NULL OR b.brand.id = :brandId) AND " +
           "(:format IS NULL OR b.format = :format) AND " +
           "(:query IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           " LOWER(b.author) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           " LOWER(b.description) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Book> searchCatalog(
            @Param("categoryId") Long categoryId,
            @Param("brandId") Long brandId,
            @Param("format") BookFormat format,
            @Param("query") String query,
            Pageable pageable
    );

    List<Book> findTop10ByOrderBySellsCountDesc();

    List<Book> findTop10ByOrderByPublicationDateDesc();

    List<Book> findTop10ByAvgRatingGreaterThanEqualOrderByAvgRatingDesc(Double minRating);

    List<Book> findTop6ByCategoryIdAndIdNot(Long categoryId, Long bookId);

    @Query("SELECT DISTINCT oi.book FROM OrderItem oi WHERE oi.order.user.id = :userId")
    List<Book> findBooksOrderedByUser(@Param("userId") Long userId);
}
