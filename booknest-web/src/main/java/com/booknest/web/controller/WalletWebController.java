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
public class WalletWebController {

    private final RestTemplate restTemplate;

    @Value("${service.wallet-url}")
    private String walletServiceUrl;

    @GetMapping("/wallet")
    public String walletPage(HttpSession session, Model model) {
        if (session.getAttribute("token") == null) return "redirect:/login";
        Long userId = (Long) session.getAttribute("userId");
        try {
            Map wallet = restTemplate.getForObject(walletServiceUrl + "/wallet/" + userId, Map.class);
            model.addAttribute("wallet", wallet);

            List<Map> statements = restTemplate.exchange(
                    walletServiceUrl + "/wallet/" + userId + "/statements",
                    HttpMethod.GET, null,
                    new ParameterizedTypeReference<List<Map>>() {}).getBody();
            model.addAttribute("statements", statements != null ? statements : List.of());
        } catch (Exception e) {
            log.error("Failed to load wallet", e);
            model.addAttribute("wallet", Map.of("currentBalance", 0));
            model.addAttribute("statements", List.of());
        }
        model.addAttribute("loggedIn", true);
        model.addAttribute("fullName", session.getAttribute("fullName"));
        model.addAttribute("role", session.getAttribute("role"));
        return "wallet";
    }

    @PostMapping("/wallet/deposit")
    public String deposit(@RequestParam BigDecimal amount, HttpSession session, RedirectAttributes ra) {
        if (session.getAttribute("token") == null) return "redirect:/login";
        Long userId = (Long) session.getAttribute("userId");
        try {
            Map<String, Object> request = Map.of("amount", amount, "remarks", "Wallet top-up");
            restTemplate.postForObject(walletServiceUrl + "/wallet/" + userId + "/deposit", request, Map.class);
            ra.addFlashAttribute("success", "₹" + amount + " added to wallet!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Failed to add money");
        }
        return "redirect:/wallet";
    }
}
