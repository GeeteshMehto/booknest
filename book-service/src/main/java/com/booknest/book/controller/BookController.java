package com.booknest.book.controller;

import com.booknest.book.dto.BookDTO;
import com.booknest.book.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/books")
@RequiredArgsConstructor
@Tag(name = "Books", description = "Book management APIs")
public class BookController {

    private final BookService bookService;

    @GetMapping
    @Operation(summary = "Get all books")
    public ResponseEntity<List<BookDTO>> getAllBooks() {
        return ResponseEntity.ok(bookService.getAllBooks());
    }

    @GetMapping("/{bookId}")
    @Operation(summary = "Get book by ID")
    public ResponseEntity<BookDTO> getBookById(@PathVariable Long bookId) {
        return ResponseEntity.ok(bookService.getBookById(bookId));
    }

    @PostMapping
    @Operation(summary = "Create a new book (Admin)")
    public ResponseEntity<BookDTO> createBook(@Valid @RequestBody BookDTO bookDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookService.createBook(bookDTO));
    }

    @PutMapping("/{bookId}")
    @Operation(summary = "Update a book (Admin)")
    public ResponseEntity<BookDTO> updateBook(@PathVariable Long bookId, @Valid @RequestBody BookDTO bookDTO) {
        return ResponseEntity.ok(bookService.updateBook(bookId, bookDTO));
    }

    @DeleteMapping("/{bookId}")
    @Operation(summary = "Delete a book (Admin)")
    public ResponseEntity<Void> deleteBook(@PathVariable Long bookId) {
        bookService.deleteBook(bookId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    @Operation(summary = "Search books by keyword")
    public ResponseEntity<List<BookDTO>> searchBooks(@RequestParam String keyword) {
        return ResponseEntity.ok(bookService.searchBooks(keyword));
    }

    @GetMapping("/filter")
    @Operation(summary = "Filter books by genre and price range")
    public ResponseEntity<List<BookDTO>> filterBooks(
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice) {
        return ResponseEntity.ok(bookService.filterBooks(genre, minPrice, maxPrice));
    }

    @GetMapping("/featured")
    @Operation(summary = "Get featured books")
    public ResponseEntity<List<BookDTO>> getFeaturedBooks() {
        return ResponseEntity.ok(bookService.getFeaturedBooks());
    }

    @PutMapping("/{bookId}/stock")
    @Operation(summary = "Update book stock")
    public ResponseEntity<BookDTO> updateStock(@PathVariable Long bookId, @RequestParam int quantity) {
        return ResponseEntity.ok(bookService.updateStock(bookId, quantity));
    }

    @PutMapping("/{bookId}/rating")
    @Operation(summary = "Update book rating")
    public ResponseEntity<BookDTO> updateRating(@PathVariable Long bookId, @RequestParam double rating) {
        return ResponseEntity.ok(bookService.updateRating(bookId, rating));
    }

    @GetMapping("/low-stock")
    @Operation(summary = "Get low stock books")
    public ResponseEntity<List<BookDTO>> getLowStockBooks(@RequestParam(defaultValue = "10") int threshold) {
        return ResponseEntity.ok(bookService.getLowStockBooks(threshold));
    }
}
