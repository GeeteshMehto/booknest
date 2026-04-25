package com.booknest.wishlist.controller;

import com.booknest.wishlist.dto.*;
import com.booknest.wishlist.service.WishlistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/wishlist")
@RequiredArgsConstructor
@Tag(name = "Wishlist", description = "Wishlist management")
public class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping("/{userId}")
    @Operation(summary = "Get user's wishlist")
    public ResponseEntity<WishlistDTO> getWishlist(@PathVariable Long userId) {
        return ResponseEntity.ok(wishlistService.getWishlist(userId));
    }

    @PostMapping("/{userId}/items")
    @Operation(summary = "Add item to wishlist")
    public ResponseEntity<WishlistDTO> addItem(@PathVariable Long userId,
                                                @Valid @RequestBody AddToWishlistRequest request) {
        return ResponseEntity.ok(wishlistService.addItem(userId, request));
    }

    @DeleteMapping("/{userId}/items/{itemId}")
    @Operation(summary = "Remove item from wishlist")
    public ResponseEntity<WishlistDTO> removeItem(@PathVariable Long userId, @PathVariable Long itemId) {
        return ResponseEntity.ok(wishlistService.removeItem(userId, itemId));
    }

    @DeleteMapping("/{userId}")
    @Operation(summary = "Clear wishlist")
    public ResponseEntity<Map<String, String>> clearWishlist(@PathVariable Long userId) {
        wishlistService.clearWishlist(userId);
        return ResponseEntity.ok(Map.of("message", "Wishlist cleared"));
    }

    @PostMapping("/{userId}/items/{itemId}/move-to-cart")
    @Operation(summary = "Move item to cart")
    public ResponseEntity<Map<String, String>> moveToCart(@PathVariable Long userId, @PathVariable Long itemId) {
        wishlistService.moveToCart(userId, itemId);
        return ResponseEntity.ok(Map.of("message", "Item moved to cart successfully"));
    }
}
