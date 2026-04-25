package com.booknest.book.service;

import com.booknest.book.dto.BookDTO;
import java.math.BigDecimal;
import java.util.List;

public interface BookService {
    BookDTO createBook(BookDTO bookDTO);
    BookDTO updateBook(Long bookId, BookDTO bookDTO);
    void deleteBook(Long bookId);
    BookDTO getBookById(Long bookId);
    List<BookDTO> getAllBooks();
    List<BookDTO> searchBooks(String keyword);
    List<BookDTO> filterBooks(String genre, BigDecimal minPrice, BigDecimal maxPrice);
    List<BookDTO> getFeaturedBooks();
    BookDTO updateStock(Long bookId, int quantity);
    BookDTO updateRating(Long bookId, double rating);
    List<BookDTO> getLowStockBooks(int threshold);
}
