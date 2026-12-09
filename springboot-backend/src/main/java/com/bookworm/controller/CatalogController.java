package com.bookworm.controller;

import com.bookworm.dto.BookDTO;
import com.bookworm.dto.BrandDTO;
import com.bookworm.dto.CategoryDTO;
import com.bookworm.entity.BookFormat;
import com.bookworm.entity.User;
import com.bookworm.service.CatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/catalog")
@Tag(name = "Catalog", description = "Book catalogue, search, filters by category/brand, bestsellers and recommendations")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/categories")
    @Operation(summary = "List all book categories")
    public ResponseEntity<List<CategoryDTO.CategoryResponse>> getCategories() {
        return ResponseEntity.ok(catalogService.getAllCategories());
    }

    @GetMapping("/brands")
    @Operation(summary = "List all publishers / brands")
    public ResponseEntity<List<BrandDTO.BrandResponse>> getBrands() {
        return ResponseEntity.ok(catalogService.getAllBrands());
    }

    @GetMapping("/books")
    @Operation(summary = "Search and filter books with pagination")
    public ResponseEntity<BookDTO.PageResponse<BookDTO.BookSummaryResponse>> getBooks(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) BookFormat format,
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection
    ) {
        return ResponseEntity.ok(catalogService.searchBooks(categoryId, brandId, format, query, page, size, sortBy, sortDirection));
    }

    @GetMapping("/books/{id}")
    @Operation(summary = "Get detailed book information and reviews by ID")
    public ResponseEntity<BookDTO.BookDetailResponse> getBookById(@PathVariable Long id) {
        return ResponseEntity.ok(catalogService.getBookById(id));
    }

    @GetMapping("/books/bestsellers")
    @Operation(summary = "Get top best-selling books")
    public ResponseEntity<List<BookDTO.BookSummaryResponse>> getBestsellers() {
        return ResponseEntity.ok(catalogService.getBestsellers());
    }

    @GetMapping("/books/new-launches")
    @Operation(summary = "Get newest book releases")
    public ResponseEntity<List<BookDTO.BookSummaryResponse>> getNewLaunches() {
        return ResponseEntity.ok(catalogService.getNewLaunches());
    }

    @GetMapping("/books/recommended")
    @Operation(summary = "Get personalized or top-rated book recommendations")
    public ResponseEntity<List<BookDTO.BookSummaryResponse>> getRecommended(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(catalogService.getRecommendedBooks(user));
    }

    @GetMapping("/books/{id}/related")
    @Operation(summary = "Get related books by category")
    public ResponseEntity<List<BookDTO.BookSummaryResponse>> getRelated(@PathVariable Long id) {
        return ResponseEntity.ok(catalogService.getRelatedBooks(id));
    }
}
