package com.booknest.cart.service;

import com.booknest.cart.dto.AddToCartRequest;
import com.booknest.cart.dto.CartDTO;

public interface CartService {
    CartDTO getCart(Long userId);
    CartDTO addItem(Long userId, AddToCartRequest request);
    CartDTO updateItemQuantity(Long userId, Long itemId, int quantity);
    CartDTO removeItem(Long userId, Long itemId);
    void clearCart(Long userId);
}
