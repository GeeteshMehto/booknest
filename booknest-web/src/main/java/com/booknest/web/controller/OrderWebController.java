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

import java.util.*;

@Controller
@RequiredArgsConstructor
@Slf4j
public class OrderWebController {

    private final RestTemplate restTemplate;

    @Value("${service.order-url}")
    private String orderServiceUrl;

    @Value("${service.cart-url}")
    private String cartServiceUrl;

    @GetMapping("/checkout")
    public String checkoutPage(HttpSession session, Model model) {
        if (session.getAttribute("token") == null) return "redirect:/login";
        Long userId = (Long) session.getAttribute("userId");
        try {
            Map cart = restTemplate.getForObject(cartServiceUrl + "/cart/" + userId, Map.class);
            model.addAttribute("cart", cart);
        } catch (Exception e) {
            model.addAttribute("cart", Map.of("items", List.of(), "totalPrice", 0));
        }
        model.addAttribute("loggedIn", true);
        model.addAttribute("fullName", session.getAttribute("fullName"));
        model.addAttribute("role", session.getAttribute("role"));
        return "checkout";
    }

    @PostMapping("/orders/place")
    public String placeOrder(@RequestParam String fullName, @RequestParam String mobileNumber,
                              @RequestParam(required = false) String flatNumber,
                              @RequestParam String city, @RequestParam String pincode,
                              @RequestParam String state, @RequestParam String modeOfPayment,
                              HttpSession session, RedirectAttributes ra) {
        if (session.getAttribute("token") == null) return "redirect:/login";
        Long userId = (Long) session.getAttribute("userId");

        try {
            Map<String, Object> address = new HashMap<>();
            address.put("fullName", fullName);
            address.put("mobileNumber", mobileNumber);
            address.put("flatNumber", flatNumber != null ? flatNumber : "");
            address.put("city", city);
            address.put("pincode", pincode);
            address.put("state", state);

            Map<String, Object> request = new HashMap<>();
            request.put("userId", userId);
            request.put("modeOfPayment", modeOfPayment);
            request.put("shippingAddress", address);

            restTemplate.postForObject(orderServiceUrl + "/orders", request, Map.class);
            ra.addFlashAttribute("success", "Order placed successfully!");
            return "redirect:/orders";
        } catch (Exception e) {
            log.error("Failed to place order", e);
            ra.addFlashAttribute("error", "Failed to place order: " + e.getMessage());
            return "redirect:/checkout";
        }
    }

    @GetMapping("/orders")
    public String ordersPage(HttpSession session, Model model) {
        if (session.getAttribute("token") == null) return "redirect:/login";
        Long userId = (Long) session.getAttribute("userId");
        try {
            List<Map> orders = restTemplate.exchange(
                    orderServiceUrl + "/orders/user/" + userId,
                    HttpMethod.GET, null,
                    new ParameterizedTypeReference<List<Map>>() {}).getBody();
            model.addAttribute("orders", orders != null ? orders : List.of());
        } catch (Exception e) {
            log.error("Failed to load orders", e);
            model.addAttribute("orders", List.of());
        }
        model.addAttribute("loggedIn", true);
        model.addAttribute("fullName", session.getAttribute("fullName"));
        model.addAttribute("role", session.getAttribute("role"));
        return "orders";
    }

    @PostMapping("/orders/{orderId}/cancel")
    public String cancelOrder(@PathVariable Long orderId, HttpSession session, RedirectAttributes ra) {
        if (session.getAttribute("token") == null) return "redirect:/login";
        try {
            restTemplate.put(orderServiceUrl + "/orders/" + orderId + "/cancel", null);
            ra.addFlashAttribute("success", "Order cancelled successfully");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Failed to cancel order");
        }
        return "redirect:/orders";
    }
}
