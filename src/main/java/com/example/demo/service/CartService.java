package com.example.demo.service;

import com.example.demo.model.CartItem;
import com.example.demo.model.Order;

import java.util.List;

public interface CartService {
    CartItem addToCart(Long productId, int quantity, Long userId);
    List<CartItem> getCartByUserId(Long userId);
    CartItem updateQuantity(Long id, int quantity, Long userId);
    void removeFromCart(Long id, Long userId);
    void clearCart(Long userId);
    Order checkout(Long userId, String receiverName, String receiverPhone, String receiverAddress);
}
