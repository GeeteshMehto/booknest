package com.booknest.book.service;

import com.booknest.book.dto.BookDTO;
import com.booknest.book.entity.Book;
import com.booknest.book.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;

    @Override
    @Transactional
    public BookDTO createBook(BookDTO dto) {
        Book book = Book.builder()
                .title(dto.getTitle())
                .author(dto.getAuthor())
                .isbn(dto.getIsbn())
                .genre(dto.getGenre())
                .publisher(dto.getPublisher())
                .price(dto.getPrice())
                .stock(dto.getStock())
                .rating(dto.getRating() != null ? dto.getRating() : 0.0)
                .description(dto.getDescription())
                .coverImageUrl(dto.getCoverImageUrl())
                .publishedDate(dto.getPublishedDate())
                .build();
        book = bookRepository.save(book);
        return toDTO(book);
    }

    @Override
    @Transactional
    public BookDTO updateBook(Long bookId, BookDTO dto) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));

        book.setTitle(dto.getTitle());
        book.setAuthor(dto.getAuthor());
        book.setIsbn(dto.getIsbn());
        book.setGenre(dto.getGenre());
        book.setPublisher(dto.getPublisher());
        book.setPrice(dto.getPrice());
        book.setStock(dto.getStock());
        book.setDescription(dto.getDescription());
        book.setCoverImageUrl(dto.getCoverImageUrl());
        book.setPublishedDate(dto.getPublishedDate());
        if (dto.getRating() != null) {
            book.setRating(dto.getRating());
        }

        book = bookRepository.save(book);
        return toDTO(book);
    }

    @Override
    @Transactional
    public void deleteBook(Long bookId) {
        if (!bookRepository.existsById(bookId)) {
            throw new RuntimeException("Book not found with id: " + bookId);
        }
        bookRepository.deleteById(bookId);
    }

    @Override
    public BookDTO getBookById(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));
        return toDTO(book);
    }

    @Override
    public List<BookDTO> getAllBooks() {
        return bookRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<BookDTO> searchBooks(String keyword) {
        return bookRepository.searchBooks(keyword).stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<BookDTO> filterBooks(String genre, BigDecimal minPrice, BigDecimal maxPrice) {
        List<Book> books;
        if (genre != null && !genre.isEmpty() && minPrice != null && maxPrice != null) {
            books = bookRepository.findByGenreAndPriceRange(genre, minPrice, maxPrice);
        } else if (genre != null && !genre.isEmpty()) {
            books = bookRepository.findByGenreIgnoreCase(genre);
        } else if (minPrice != null && maxPrice != null) {
            books = bookRepository.findByPriceRange(minPrice, maxPrice);
        } else {
            books = bookRepository.findAll();
        }
        return books.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<BookDTO> getFeaturedBooks() {
        return bookRepository.findFeaturedBooks().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public BookDTO updateStock(Long bookId, int quantity) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));
        int newStock = book.getStock() + quantity;
        if (newStock < 0) {
            throw new RuntimeException("Insufficient stock for book: " + book.getTitle());
        }
        book.setStock(newStock);
        book = bookRepository.save(book);
        return toDTO(book);
    }

    @Override
    @Transactional
    public BookDTO updateRating(Long bookId, double rating) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));
        book.setRating(rating);
        book = bookRepository.save(book);
        return toDTO(book);
    }

    @Override
    public List<BookDTO> getLowStockBooks(int threshold) {
        return bookRepository.findByStockLessThan(threshold).stream().map(this::toDTO).collect(Collectors.toList());
    }

    private BookDTO toDTO(Book book) {
        return BookDTO.builder()
                .bookId(book.getBookId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .isbn(book.getIsbn())
                .genre(book.getGenre())
                .publisher(book.getPublisher())
                .price(book.getPrice())
                .stock(book.getStock())
                .rating(book.getRating())
                .description(book.getDescription())
                .coverImageUrl(book.getCoverImageUrl())
                .publishedDate(book.getPublishedDate())
                .build();
    }
}
