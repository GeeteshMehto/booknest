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
public class WishlistWebController {

    private final RestTemplate restTemplate;

    @Value("${service.wishlist-url}")
    private String wishlistServiceUrl;

    @GetMapping("/wishlist")
    public String wishlistPage(HttpSession session, Model model) {
        if (session.getAttribute("token") == null) return "redirect:/login";
        Long userId = (Long) session.getAttribute("userId");
        try {
            Map wishlist = restTemplate.getForObject(wishlistServiceUrl + "/wishlist/" + userId, Map.class);
            model.addAttribute("wishlist", wishlist);
        } catch (Exception e) {
            log.error("Failed to load wishlist", e);
            model.addAttribute("wishlist", Map.of("items", List.of()));
        }
        model.addAttribute("loggedIn", true);
        model.addAttribute("fullName", session.getAttribute("fullName"));
        model.addAttribute("role", session.getAttribute("role"));
        return "wishlist";
    }

    @PostMapping("/wishlist/add")
    public String addToWishlist(@RequestParam Long bookId, @RequestParam String bookTitle,
                                 @RequestParam BigDecimal bookPrice, HttpSession session, RedirectAttributes ra) {
        if (session.getAttribute("token") == null) return "redirect:/login";
        Long userId = (Long) session.getAttribute("userId");
        try {
            Map<String, Object> request = Map.of("bookId", bookId, "bookTitle", bookTitle, "bookPrice", bookPrice);
            restTemplate.postForObject(wishlistServiceUrl + "/wishlist/" + userId + "/items", request, Map.class);
            ra.addFlashAttribute("success", "Added to wishlist!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Already in wishlist or failed to add");
        }
        return "redirect:/books/" + bookId;
    }

    @PostMapping("/wishlist/remove/{itemId}")
    public String removeFromWishlist(@PathVariable Long itemId, HttpSession session) {
        if (session.getAttribute("token") == null) return "redirect:/login";
        Long userId = (Long) session.getAttribute("userId");
        try {
            restTemplate.delete(wishlistServiceUrl + "/wishlist/" + userId + "/items/" + itemId);
        } catch (Exception e) {
            log.error("Failed to remove from wishlist", e);
        }
        return "redirect:/wishlist";
    }

    @PostMapping("/wishlist/move-to-cart/{itemId}")
    public String moveToCart(@PathVariable Long itemId, HttpSession session, RedirectAttributes ra) {
        if (session.getAttribute("token") == null) return "redirect:/login";
        Long userId = (Long) session.getAttribute("userId");
        try {
            restTemplate.postForObject(
                    wishlistServiceUrl + "/wishlist/" + userId + "/items/" + itemId + "/move-to-cart",
                    null, Map.class);
            ra.addFlashAttribute("success", "Item moved to cart!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Failed to move to cart");
        }
        return "redirect:/wishlist";
    }
}
