package com.example.demo.util;

import com.example.demo.model.Order;

public class PermissionChecker {
    
    public static void checkOrderOwnership(Order order, Long userId) {
        if (!order.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权操作此订单");
        }
    }
    
    public static void checkOrderStatus(Order order, String expectedStatus) {
        if (!order.getStatus().name().equals(expectedStatus)) {
            throw new IllegalArgumentException("订单状态不允许此操作");
        }
    }
}
