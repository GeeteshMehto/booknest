package com.booknest.web.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Controller
@RequiredArgsConstructor
@Slf4j
public class BookWebController {

    private final RestTemplate restTemplate;

    @Value("${service.book-url}")
    private String bookServiceUrl;

    @Value("${service.review-url}")
    private String reviewServiceUrl;

    @GetMapping("/home")
    public String home(Model model, HttpSession session) {
        try {
            List<Map> featured = restTemplate.exchange(
                    bookServiceUrl + "/books/featured",
                    HttpMethod.GET, null,
                    new ParameterizedTypeReference<List<Map>>() {}).getBody();
            model.addAttribute("featuredBooks", featured != null ? featured : List.of());

            List<Map> allBooks = restTemplate.exchange(
                    bookServiceUrl + "/books",
                    HttpMethod.GET, null,
                    new ParameterizedTypeReference<List<Map>>() {}).getBody();
            model.addAttribute("books", allBooks != null ? allBooks : List.of());
        } catch (Exception e) {
            log.error("Failed to load books", e);
            model.addAttribute("featuredBooks", List.of());
            model.addAttribute("books", List.of());
        }
        addSessionAttributes(model, session);
        return "home";
    }

    @GetMapping("/books")
    public String booksPage(@RequestParam(required = false) String keyword,
                             @RequestParam(required = false) String genre,
                             Model model, HttpSession session) {
        try {
            List<Map> books;
            if (keyword != null && !keyword.isEmpty()) {
                books = restTemplate.exchange(
                        bookServiceUrl + "/books/search?keyword=" + keyword,
                        HttpMethod.GET, null,
                        new ParameterizedTypeReference<List<Map>>() {}).getBody();
                model.addAttribute("keyword", keyword);
            } else if (genre != null && !genre.isEmpty()) {
                books = restTemplate.exchange(
                        bookServiceUrl + "/books/filter?genre=" + genre,
                        HttpMethod.GET, null,
                        new ParameterizedTypeReference<List<Map>>() {}).getBody();
                model.addAttribute("selectedGenre", genre);
            } else {
                books = restTemplate.exchange(
                        bookServiceUrl + "/books",
                        HttpMethod.GET, null,
                        new ParameterizedTypeReference<List<Map>>() {}).getBody();
            }
            model.addAttribute("books", books != null ? books : List.of());
        } catch (Exception e) {
            log.error("Failed to load books", e);
            model.addAttribute("books", List.of());
        }
        addSessionAttributes(model, session);
        return "books";
    }

    @GetMapping("/books/{bookId}")
    public String bookDetail(@PathVariable Long bookId, Model model, HttpSession session) {
        try {
            Map book = restTemplate.getForObject(bookServiceUrl + "/books/" + bookId, Map.class);
            model.addAttribute("book", book);

            List<Map> reviews = restTemplate.exchange(
                    reviewServiceUrl + "/reviews/book/" + bookId,
                    HttpMethod.GET, null,
                    new ParameterizedTypeReference<List<Map>>() {}).getBody();
            model.addAttribute("reviews", reviews != null ? reviews : List.of());
        } catch (Exception e) {
            log.error("Failed to load book detail", e);
        }
        addSessionAttributes(model, session);
        return "book-detail";
    }

    private void addSessionAttributes(Model model, HttpSession session) {
        model.addAttribute("loggedIn", session.getAttribute("token") != null);
        model.addAttribute("fullName", session.getAttribute("fullName"));
        model.addAttribute("role", session.getAttribute("role"));
        model.addAttribute("userId", session.getAttribute("userId"));
    }
}
