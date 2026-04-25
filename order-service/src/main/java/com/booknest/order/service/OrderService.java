package com.booknest.order.service;

import com.booknest.order.dto.OrderDTO;
import com.booknest.order.dto.PlaceOrderRequest;
import java.util.List;

public interface OrderService {
    OrderDTO placeOrder(PlaceOrderRequest request);
    OrderDTO getOrderById(Long orderId);
    List<OrderDTO> getOrdersByUser(Long userId);
    List<OrderDTO> getAllOrders();
    OrderDTO updateOrderStatus(Long orderId, String status);
    OrderDTO cancelOrder(Long orderId);
    boolean hasUserPurchasedBook(Long userId, Long bookId);
}
