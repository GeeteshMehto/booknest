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
import java.util.*;

@Controller
@RequiredArgsConstructor
@Slf4j
public class CartWebController {

    private final RestTemplate restTemplate;

    @Value("${service.cart-url}")
    private String cartServiceUrl;

    @GetMapping("/cart")
    public String cartPage(HttpSession session, Model model) {
        if (session.getAttribute("token") == null) return "redirect:/login";
        Long userId = (Long) session.getAttribute("userId");
        try {
            Map cart = restTemplate.getForObject(cartServiceUrl + "/cart/" + userId, Map.class);
            model.addAttribute("cart", cart);
        } catch (Exception e) {
            log.error("Failed to load cart", e);
            model.addAttribute("cart", Map.of("items", List.of(), "totalPrice", 0));
        }
        model.addAttribute("loggedIn", true);
        model.addAttribute("fullName", session.getAttribute("fullName"));
        model.addAttribute("role", session.getAttribute("role"));
        return "cart";
    }

    @PostMapping("/cart/add")
    public String addToCart(@RequestParam Long bookId, @RequestParam String bookTitle,
                             @RequestParam BigDecimal price, @RequestParam(defaultValue = "1") int quantity,
                             HttpSession session, RedirectAttributes ra) {
        if (session.getAttribute("token") == null) return "redirect:/login";
        Long userId = (Long) session.getAttribute("userId");
        try {
            Map<String, Object> request = new HashMap<>();
            request.put("bookId", bookId);
            request.put("bookTitle", bookTitle);
            request.put("price", price);
            request.put("quantity", quantity);
            restTemplate.postForObject(cartServiceUrl + "/cart/" + userId + "/items", request, Map.class);
            ra.addFlashAttribute("success", "Added to cart!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Failed to add to cart");
        }
        return "redirect:/books/" + bookId;
    }

    @PostMapping("/cart/remove/{itemId}")
    public String removeFromCart(@PathVariable Long itemId, HttpSession session) {
        if (session.getAttribute("token") == null) return "redirect:/login";
        Long userId = (Long) session.getAttribute("userId");
        try {
            restTemplate.delete(cartServiceUrl + "/cart/" + userId + "/items/" + itemId);
        } catch (Exception e) {
            log.error("Failed to remove item", e);
        }
        return "redirect:/cart";
    }

    @PostMapping("/cart/clear")
    public String clearCart(HttpSession session) {
        if (session.getAttribute("token") == null) return "redirect:/login";
        Long userId = (Long) session.getAttribute("userId");
        try {
            restTemplate.delete(cartServiceUrl + "/cart/" + userId);
        } catch (Exception e) {
            log.error("Failed to clear cart", e);
        }
        return "redirect:/cart";
    }
}
