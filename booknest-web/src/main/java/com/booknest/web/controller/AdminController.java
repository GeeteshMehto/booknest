package com.booknest.web.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
@Slf4j
public class AdminController {

    private final RestTemplate restTemplate;

    @Value("${service.book-url}")
    private String bookServiceUrl;

    @Value("${service.order-url}")
    private String orderServiceUrl;

    @Value("${service.auth-url}")
    private String authServiceUrl;

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        try {
            List<Map> books = restTemplate.exchange(bookServiceUrl + "/books",
                    HttpMethod.GET, null, new ParameterizedTypeReference<List<Map>>() {}).getBody();
            List<Map> orders = restTemplate.exchange(orderServiceUrl + "/orders",
                    HttpMethod.GET, null, new ParameterizedTypeReference<List<Map>>() {}).getBody();
            List<Map> lowStock = restTemplate.exchange(bookServiceUrl + "/books/low-stock?threshold=10",
                    HttpMethod.GET, null, new ParameterizedTypeReference<List<Map>>() {}).getBody();

            model.addAttribute("totalBooks", books != null ? books.size() : 0);
            model.addAttribute("totalOrders", orders != null ? orders.size() : 0);
            model.addAttribute("lowStockBooks", lowStock != null ? lowStock : List.of());
            model.addAttribute("recentOrders", orders != null ? orders.stream().limit(10).toList() : List.of());

            // Calculate total revenue
            double totalRevenue = 0;
            if (orders != null) {
                for (Map order : orders) {
                    if (!"CANCELLED".equals(order.get("orderStatus"))) {
                        totalRevenue += ((Number) order.get("amountPaid")).doubleValue();
                    }
                }
            }
            model.addAttribute("totalRevenue", totalRevenue);
        } catch (Exception e) {
            log.error("Failed to load dashboard", e);
        }
        addAdminAttributes(model, session);
        return "admin/dashboard";
    }

    @GetMapping("/books")
    public String manageBooks(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        try {
            List<Map> books = restTemplate.exchange(bookServiceUrl + "/books",
                    HttpMethod.GET, null, new ParameterizedTypeReference<List<Map>>() {}).getBody();
            model.addAttribute("books", books != null ? books : List.of());
        } catch (Exception e) {
            model.addAttribute("books", List.of());
        }
        addAdminAttributes(model, session);
        return "admin/manage-books";
    }

    @PostMapping("/books/add")
    public String addBook(@RequestParam String title, @RequestParam String author,
                           @RequestParam String isbn, @RequestParam String genre,
                           @RequestParam(required = false) String publisher,
                           @RequestParam BigDecimal price, @RequestParam int stock,
                           @RequestParam(required = false) String description,
                           HttpSession session, RedirectAttributes ra) {
        if (!isAdmin(session)) return "redirect:/login";
        try {
            Map<String, Object> book = new HashMap<>();
            book.put("title", title);
            book.put("author", author);
            book.put("isbn", isbn);
            book.put("genre", genre);
            book.put("publisher", publisher != null ? publisher : "");
            book.put("price", price);
            book.put("stock", stock);
            book.put("description", description != null ? description : "");
            book.put("rating", 0.0);
            book.put("coverImageUrl", "");
            book.put("publishedDate", LocalDate.now().toString());

            restTemplate.postForObject(bookServiceUrl + "/books", book, Map.class);
            ra.addFlashAttribute("success", "Book added successfully!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Failed to add book: " + e.getMessage());
        }
        return "redirect:/admin/books";
    }

    @PostMapping("/books/delete/{bookId}")
    public String deleteBook(@PathVariable Long bookId, HttpSession session, RedirectAttributes ra) {
        if (!isAdmin(session)) return "redirect:/login";
        try {
            restTemplate.delete(bookServiceUrl + "/books/" + bookId);
            ra.addFlashAttribute("success", "Book deleted");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Failed to delete book");
        }
        return "redirect:/admin/books";
    }

    @GetMapping("/orders")
    public String manageOrders(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        try {
            List<Map> orders = restTemplate.exchange(orderServiceUrl + "/orders",
                    HttpMethod.GET, null, new ParameterizedTypeReference<List<Map>>() {}).getBody();
            model.addAttribute("orders", orders != null ? orders : List.of());
        } catch (Exception e) {
            model.addAttribute("orders", List.of());
        }
        addAdminAttributes(model, session);
        return "admin/manage-orders";
    }

    @PostMapping("/orders/{orderId}/status")
    public String updateOrderStatus(@PathVariable Long orderId, @RequestParam String status,
                                      HttpSession session, RedirectAttributes ra) {
        if (!isAdmin(session)) return "redirect:/login";
        try {
            restTemplate.put(orderServiceUrl + "/orders/" + orderId + "/status?status=" + status, null);
            ra.addFlashAttribute("success", "Order status updated");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Failed to update status");
        }
        return "redirect:/admin/orders";
    }

    @GetMapping("/users")
    public String manageUsers(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        try {
            List<Map> users = restTemplate.exchange(authServiceUrl + "/auth/users",
                    HttpMethod.GET, null, new ParameterizedTypeReference<List<Map>>() {}).getBody();
            model.addAttribute("users", users != null ? users : List.of());
        } catch (Exception e) {
            model.addAttribute("users", List.of());
        }
        addAdminAttributes(model, session);
        return "admin/manage-users";
    }

    private boolean isAdmin(HttpSession session) {
        return "ADMIN".equals(session.getAttribute("role")) && session.getAttribute("token") != null;
    }

    private void addAdminAttributes(Model model, HttpSession session) {
        model.addAttribute("loggedIn", true);
        model.addAttribute("fullName", session.getAttribute("fullName"));
        model.addAttribute("role", session.getAttribute("role"));
    }
}
