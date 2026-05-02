package com.example.demo.service.impl;

import com.example.demo.model.CartItem;
import com.example.demo.model.Order;
import com.example.demo.model.Product;
import com.example.demo.repository.CartRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.service.CartService;
import com.example.demo.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CartServiceImpl implements CartService {
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final OrderService orderService;

    public CartServiceImpl(CartRepository cartRepository, ProductRepository productRepository, OrderService orderService) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.orderService = orderService;
    }

    @Override
    public CartItem addToCart(Long productId, int quantity, Long userId) {
        Optional<Product> productOpt = productRepository.findById(productId);
        if (!productOpt.isPresent()) {
            return null;
        }
        Product product = productOpt.get();

        List<CartItem> existingItems = cartRepository.findByUserId(userId);
        for (CartItem item : existingItems) {
            if (item.getProductId().equals(productId)) {
                item.setQuantity(item.getQuantity() + quantity);
                return cartRepository.save(item);
            }
        }

        CartItem item = new CartItem();
        item.setProductId(productId);
        item.setProductName(product.getName());
        item.setPrice(product.getPrice());
        item.setQuantity(quantity);
        item.setUserId(userId);
        return cartRepository.save(item);
    }

    @Override
    public List<CartItem> getCartByUserId(Long userId) {
        return cartRepository.findByUserId(userId);
    }

    @Override
    public CartItem updateQuantity(Long id, int quantity, Long userId) {
        Optional<CartItem> itemOpt = cartRepository.findById(id);
        if (itemOpt.isPresent()) {
            CartItem item = itemOpt.get();
            if (!item.getUserId().equals(userId)) {
                return null;
            }
            item.setQuantity(quantity);
            return cartRepository.save(item);
        }
        return null;
    }

    @Override
    public void removeFromCart(Long id, Long userId) {
        Optional<CartItem> itemOpt = cartRepository.findById(id);
        if (itemOpt.isPresent()) {
            CartItem item = itemOpt.get();
            if (item.getUserId().equals(userId)) {
                cartRepository.delete(item);
            }
        }
    }

    @Override
    public void clearCart(Long userId) {
        List<CartItem> items = cartRepository.findByUserId(userId);
        cartRepository.deleteAll(items);
    }

    @Override
    @Transactional
    public Order checkout(Long userId, String receiverName, String receiverPhone, String receiverAddress) {
        List<CartItem> items = cartRepository.findByUserId(userId);
        if (items.isEmpty()) {
            throw new IllegalArgumentException("购物车为空");
        }
        
        List<Long> productIds = items.stream()
            .map(CartItem::getProductId)
            .collect(Collectors.toList());
        
        List<Integer> quantities = items.stream()
            .map(CartItem::getQuantity)
            .collect(Collectors.toList());
        
        Order order = orderService.createOrder(userId, productIds, quantities,
            receiverName, receiverPhone, receiverAddress);
        
        cartRepository.deleteAll(items);
        
        return order;
    }
}
