package com.booknest.order.service;

import com.booknest.order.dto.*;
import com.booknest.order.entity.Address;
import com.booknest.order.entity.Order;
import com.booknest.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;

    @Value("${service.wallet-url}")
    private String walletServiceUrl;

    @Value("${service.cart-url}")
    private String cartServiceUrl;

    @Value("${service.book-url}")
    private String bookServiceUrl;

    @Value("${service.notification-url}")
    private String notificationServiceUrl;

    @Override
    @Transactional
    public OrderDTO placeOrder(PlaceOrderRequest request) {
        // 1. Get cart
        Map cartResponse;
        try {
            cartResponse = restTemplate.getForObject(
                    cartServiceUrl + "/cart/" + request.getUserId(), Map.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch cart: " + e.getMessage());
        }

        if (cartResponse == null || cartResponse.get("items") == null) {
            throw new RuntimeException("Cart is empty");
        }

        List<Map<String, Object>> items = (List<Map<String, Object>>) cartResponse.get("items");
        if (items.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        BigDecimal totalAmount = new BigDecimal(cartResponse.get("totalPrice").toString());
        int totalQuantity = items.stream().mapToInt(i -> ((Number) i.get("quantity")).intValue()).sum();

        // Build order items description
        StringBuilder orderItemsBuilder = new StringBuilder();
        for (Map<String, Object> item : items) {
            orderItemsBuilder.append(item.get("bookId")).append(":").append(item.get("bookTitle"))
                    .append(":").append(item.get("quantity")).append(";");
        }

        // 2. Handle payment
        if ("WALLET".equalsIgnoreCase(request.getModeOfPayment())) {
            try {
                Map<String, Object> deductRequest = new HashMap<>();
                deductRequest.put("amount", totalAmount);
                deductRequest.put("orderId", 0);
                deductRequest.put("remarks", "Payment for order");

                restTemplate.postForObject(
                        walletServiceUrl + "/wallet/" + request.getUserId() + "/deduct",
                        deductRequest, Map.class);
            } catch (Exception e) {
                throw new RuntimeException("Payment failed: " + e.getMessage());
            }
        }

        // 3. Create order
        Address address = Address.builder()
                .customerId(request.getUserId())
                .fullName(request.getShippingAddress().getFullName())
                .mobileNumber(request.getShippingAddress().getMobileNumber())
                .flatNumber(request.getShippingAddress().getFlatNumber())
                .city(request.getShippingAddress().getCity())
                .pincode(request.getShippingAddress().getPincode())
                .state(request.getShippingAddress().getState())
                .build();

        Order order = Order.builder()
                .userId(request.getUserId())
                .amountPaid(totalAmount)
                .modeOfPayment(request.getModeOfPayment())
                .orderStatus(Order.OrderStatus.PLACED)
                .quantity(totalQuantity)
                .orderItems(orderItemsBuilder.toString())
                .shippingAddress(address)
                .build();

        order = orderRepository.save(order);

        // 4. Update stock for each book
        for (Map<String, Object> item : items) {
            try {
                Long bookId = Long.valueOf(item.get("bookId").toString());
                int qty = ((Number) item.get("quantity")).intValue();
                restTemplate.put(bookServiceUrl + "/books/" + bookId + "/stock?quantity=" + (-qty), null);
            } catch (Exception e) {
                log.error("Failed to update stock for book: {}", item.get("bookId"), e);
            }
        }

        // 5. Clear cart
        try {
            restTemplate.delete(cartServiceUrl + "/cart/" + request.getUserId());
        } catch (Exception e) {
            log.error("Failed to clear cart", e);
        }

        // 6. Send notification
        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("userId", request.getUserId());
            notification.put("type", "ORDER_PLACED");
            notification.put("message", "Your order #" + order.getOrderId() + " has been placed successfully! Amount: ₹" + totalAmount);
            restTemplate.postForObject(notificationServiceUrl + "/notifications", notification, Map.class);
        } catch (Exception e) {
            log.error("Failed to send notification", e);
        }

        return toDTO(order);
    }

    @Override
    public OrderDTO getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
        return toDTO(order);
    }

    @Override
    public List<OrderDTO> getOrdersByUser(Long userId) {
        return orderRepository.findByUserIdOrderByOrderDateDesc(userId).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<OrderDTO> getAllOrders() {
        return orderRepository.findAllByOrderByOrderDateDesc().stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public OrderDTO updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        Order.OrderStatus newStatus = Order.OrderStatus.valueOf(status.toUpperCase());
        order.setOrderStatus(newStatus);
        order = orderRepository.save(order);

        // Send notification
        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("userId", order.getUserId());
            notification.put("type", "ORDER_" + newStatus.name());
            notification.put("message", "Your order #" + orderId + " status updated to: " + newStatus.name());
            restTemplate.postForObject(notificationServiceUrl + "/notifications", notification, Map.class);
        } catch (Exception e) {
            log.error("Failed to send status update notification", e);
        }

        return toDTO(order);
    }

    @Override
    @Transactional
    public OrderDTO cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        if (order.getOrderStatus() == Order.OrderStatus.DELIVERED) {
            throw new RuntimeException("Cannot cancel a delivered order");
        }

        order.setOrderStatus(Order.OrderStatus.CANCELLED);

        // Refund to wallet if paid via wallet
        if ("WALLET".equalsIgnoreCase(order.getModeOfPayment())) {
            try {
                Map<String, Object> depositRequest = new HashMap<>();
                depositRequest.put("amount", order.getAmountPaid());
                depositRequest.put("remarks", "Refund for cancelled order #" + orderId);

                restTemplate.postForObject(
                        walletServiceUrl + "/wallet/" + order.getUserId() + "/deposit",
                        depositRequest, Map.class);
            } catch (Exception e) {
                log.error("Failed to process refund", e);
            }
        }

        order = orderRepository.save(order);
        return toDTO(order);
    }

    @Override
    public boolean hasUserPurchasedBook(Long userId, Long bookId) {
        return orderRepository.existsByUserIdAndOrderItemsContaining(userId, bookId.toString() + ":");
    }

    private OrderDTO toDTO(Order order) {
        AddressDTO addressDTO = null;
        if (order.getShippingAddress() != null) {
            Address addr = order.getShippingAddress();
            addressDTO = AddressDTO.builder()
                    .addressId(addr.getAddressId())
                    .customerId(addr.getCustomerId())
                    .fullName(addr.getFullName())
                    .mobileNumber(addr.getMobileNumber())
                    .flatNumber(addr.getFlatNumber())
                    .city(addr.getCity())
                    .pincode(addr.getPincode())
                    .state(addr.getState())
                    .build();
        }

        return OrderDTO.builder()
                .orderId(order.getOrderId())
                .userId(order.getUserId())
                .orderDate(order.getOrderDate())
                .amountPaid(order.getAmountPaid())
                .modeOfPayment(order.getModeOfPayment())
                .orderStatus(order.getOrderStatus().name())
                .quantity(order.getQuantity())
                .orderItems(order.getOrderItems())
                .shippingAddress(addressDTO)
                .build();
    }
}
