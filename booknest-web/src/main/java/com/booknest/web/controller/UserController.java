package com.booknest.web.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final RestTemplate restTemplate;

    @Value("${service.auth-url}")
    private String authServiceUrl;

    @GetMapping("/")
    public String home() {
        return "redirect:/home";
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        if (session.getAttribute("token") != null) {
            return "redirect:/home";
        }
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
                         HttpSession session, RedirectAttributes ra) {
        try {
            Map<String, Object> request = Map.of("email", email, "password", password);
            Map response = restTemplate.postForObject(authServiceUrl + "/auth/login", request, Map.class);

            if (response != null) {
                session.setAttribute("token", response.get("token"));
                session.setAttribute("userId", ((Number) response.get("userId")).longValue());
                session.setAttribute("email", response.get("email"));
                session.setAttribute("role", response.get("role"));
                session.setAttribute("fullName", response.get("fullName"));
                return "redirect:/home";
            }
        } catch (Exception e) {
            log.error("Login failed", e);
            ra.addFlashAttribute("error", "Invalid email or password");
        }
        return "redirect:/login";
    }

    @GetMapping("/register")
    public String registerPage(HttpSession session) {
        if (session.getAttribute("token") != null) {
            return "redirect:/home";
        }
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String fullName, @RequestParam String email,
                            @RequestParam String password, @RequestParam(required = false) String mobile,
                            HttpSession session, RedirectAttributes ra) {
        try {
            Map<String, Object> request = Map.of(
                    "fullName", fullName,
                    "email", email,
                    "password", password,
                    "mobile", mobile != null ? mobile : ""
            );
            Map response = restTemplate.postForObject(authServiceUrl + "/auth/register", request, Map.class);

            if (response != null) {
                session.setAttribute("token", response.get("token"));
                session.setAttribute("userId", ((Number) response.get("userId")).longValue());
                session.setAttribute("email", response.get("email"));
                session.setAttribute("role", response.get("role"));
                session.setAttribute("fullName", response.get("fullName"));
                return "redirect:/home";
            }
        } catch (Exception e) {
            log.error("Registration failed", e);
            ra.addFlashAttribute("error", "Registration failed. Email may already be registered.");
        }
        return "redirect:/register";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    @GetMapping("/profile")
    public String profilePage(HttpSession session, Model model) {
        if (session.getAttribute("token") == null) return "redirect:/login";
        model.addAttribute("fullName", session.getAttribute("fullName"));
        model.addAttribute("email", session.getAttribute("email"));
        model.addAttribute("role", session.getAttribute("role"));
        return "profile";
    }
}
