package com.booknest.wishlist.service;

import com.booknest.wishlist.dto.*;
import java.util.List;

public interface WishlistService {
    WishlistDTO getWishlist(Long userId);
    WishlistDTO addItem(Long userId, AddToWishlistRequest request);
    WishlistDTO removeItem(Long userId, Long itemId);
    void clearWishlist(Long userId);
    void moveToCart(Long userId, Long itemId);
}
