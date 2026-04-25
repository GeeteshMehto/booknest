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

import java.util.*;

@Controller
@RequiredArgsConstructor
@Slf4j
public class NotificationWebController {

    private final RestTemplate restTemplate;

    @Value("${service.notification-url}")
    private String notificationServiceUrl;

    @GetMapping("/notifications")
    public String notificationsPage(HttpSession session, Model model) {
        if (session.getAttribute("token") == null) return "redirect:/login";
        Long userId = (Long) session.getAttribute("userId");
        try {
            List<Map> notifications = restTemplate.exchange(
                    notificationServiceUrl + "/notifications/user/" + userId,
                    HttpMethod.GET, null,
                    new ParameterizedTypeReference<List<Map>>() {}).getBody();
            model.addAttribute("notifications", notifications != null ? notifications : List.of());
        } catch (Exception e) {
            log.error("Failed to load notifications", e);
            model.addAttribute("notifications", List.of());
        }
        model.addAttribute("loggedIn", true);
        model.addAttribute("fullName", session.getAttribute("fullName"));
        model.addAttribute("role", session.getAttribute("role"));
        return "notifications";
    }

    @PostMapping("/notifications/{id}/read")
    public String markAsRead(@PathVariable Long id, HttpSession session) {
        if (session.getAttribute("token") == null) return "redirect:/login";
        try {
            restTemplate.put(notificationServiceUrl + "/notifications/" + id + "/read", null);
        } catch (Exception e) {
            log.error("Failed to mark as read", e);
        }
        return "redirect:/notifications";
    }

    @PostMapping("/notifications/read-all")
    public String markAllAsRead(HttpSession session) {
        if (session.getAttribute("token") == null) return "redirect:/login";
        Long userId = (Long) session.getAttribute("userId");
        try {
            restTemplate.put(notificationServiceUrl + "/notifications/user/" + userId + "/read-all", null);
        } catch (Exception e) {
            log.error("Failed to mark all as read", e);
        }
        return "redirect:/notifications";
    }
}
