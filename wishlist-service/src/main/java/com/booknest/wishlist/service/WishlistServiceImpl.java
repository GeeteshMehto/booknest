package com.booknest.wishlist.service;

import com.booknest.wishlist.dto.*;
import com.booknest.wishlist.entity.Wishlist;
import com.booknest.wishlist.entity.WishlistItem;
import com.booknest.wishlist.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class WishlistServiceImpl implements WishlistService {

    private final WishlistRepository wishlistRepository;
    private final RestTemplate restTemplate;

    @Value("${service.cart-url}")
    private String cartServiceUrl;

    @Override
    public WishlistDTO getWishlist(Long userId) {
        Wishlist wishlist = wishlistRepository.findByUserId(userId)
                .orElse(Wishlist.builder().userId(userId).items(new ArrayList<>()).build());
        return toDTO(wishlist);
    }

    @Override
    @Transactional
    public WishlistDTO addItem(Long userId, AddToWishlistRequest request) {
        Wishlist wishlist = wishlistRepository.findByUserId(userId)
                .orElse(Wishlist.builder().userId(userId).items(new ArrayList<>()).build());

        boolean exists = wishlist.getItems().stream()
                .anyMatch(i -> i.getBookId().equals(request.getBookId()));
        if (exists) {
            throw new RuntimeException("Book already in wishlist");
        }

        WishlistItem item = WishlistItem.builder()
                .bookId(request.getBookId())
                .bookTitle(request.getBookTitle())
                .bookPrice(request.getBookPrice())
                .wishlist(wishlist)
                .build();
        wishlist.getItems().add(item);
        wishlist = wishlistRepository.save(wishlist);
        return toDTO(wishlist);
    }

    @Override
    @Transactional
    public WishlistDTO removeItem(Long userId, Long itemId) {
        Wishlist wishlist = wishlistRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Wishlist not found"));
        wishlist.getItems().removeIf(i -> i.getItemId().equals(itemId));
        wishlist = wishlistRepository.save(wishlist);
        return toDTO(wishlist);
    }

    @Override
    @Transactional
    public void clearWishlist(Long userId) {
        Wishlist wishlist = wishlistRepository.findByUserId(userId).orElse(null);
        if (wishlist != null) {
            wishlist.getItems().clear();
            wishlistRepository.save(wishlist);
        }
    }

    @Override
    @Transactional
    public void moveToCart(Long userId, Long itemId) {
        Wishlist wishlist = wishlistRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Wishlist not found"));

        WishlistItem item = wishlist.getItems().stream()
                .filter(i -> i.getItemId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Item not found in wishlist"));

        // Add to cart via REST call
        Map<String, Object> cartRequest = new HashMap<>();
        cartRequest.put("bookId", item.getBookId());
        cartRequest.put("bookTitle", item.getBookTitle());
        cartRequest.put("price", item.getBookPrice());
        cartRequest.put("quantity", 1);

        try {
            restTemplate.postForObject(cartServiceUrl + "/cart/" + userId + "/items", cartRequest, Map.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to add to cart: " + e.getMessage());
        }

        // Remove from wishlist
        wishlist.getItems().remove(item);
        wishlistRepository.save(wishlist);
    }

    private WishlistDTO toDTO(Wishlist wishlist) {
        return WishlistDTO.builder()
                .wishlistId(wishlist.getWishlistId())
                .userId(wishlist.getUserId())
                .createdAt(wishlist.getCreatedAt())
                .items(wishlist.getItems().stream()
                        .map(i -> WishlistItemDTO.builder()
                                .itemId(i.getItemId())
                                .bookId(i.getBookId())
                                .bookTitle(i.getBookTitle())
                                .bookPrice(i.getBookPrice())
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }
}
