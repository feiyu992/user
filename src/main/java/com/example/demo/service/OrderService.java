package com.example.demo.service;

import com.example.demo.model.Order;
import com.example.demo.model.OrderStatus;

import java.util.List;
import java.util.Optional;

public interface OrderService {
    Order createOrder(Long userId, List<Long> productIds, List<Integer> quantities,
                     String receiverName, String receiverPhone, String receiverAddress);
    Optional<Order> getOrderById(Long id);
    Optional<Order> getOrderByOrderNo(String orderNo);
    List<Order> getOrdersByUserId(Long userId);
    List<Order> getOrdersByUserIdAndStatus(Long userId, OrderStatus status);
    List<Order> getOrdersByStatus(OrderStatus status);
    List<Order> findAll();
    Order payOrder(Long orderId, Long userId);
    Order shipOrder(Long orderId);
    Order completeOrder(Long orderId, Long userId);
    Order cancelOrder(Long orderId, Long userId, boolean isAdmin);
}
