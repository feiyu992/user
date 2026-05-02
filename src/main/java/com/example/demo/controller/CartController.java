package com.example.demo.controller;

import com.example.demo.dto.CartAddRequest;
import com.example.demo.dto.CartCheckoutRequest;
import com.example.demo.model.CartItem;
import com.example.demo.model.Order;
import com.example.demo.model.Result;
import com.example.demo.model.User;
import com.example.demo.service.CartService;
import com.example.demo.service.UserService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/cart")
@Validated
public class CartController {
    private final CartService cartService;
    private final UserService userService;

    public CartController(CartService cartService, UserService userService) {
        this.cartService = cartService;
        this.userService = userService;
    }

    private Long getCurrentUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        User user = userService.getUserByToken(token);
        return user != null ? user.getId() : null;
    }

    @PostMapping
    public Result<CartItem> addToCart(@Valid @RequestBody CartAddRequest request, HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        CartItem item = cartService.addToCart(request.getProductId(), request.getQuantity(), userId);
        if (item == null) {
            return Result.error(404, "商品不存在");
        }
        return Result.success(item);
    }

    @GetMapping
    public Result<List<CartItem>> getCart(HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        List<CartItem> items = cartService.getCartByUserId(userId);
        return Result.success(items);
    }

    @PutMapping("/{id}")
    public Result<CartItem> updateQuantity(@PathVariable Long id, @RequestParam int quantity, HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        CartItem item = cartService.updateQuantity(id, quantity, userId);
        if (item == null) {
            return Result.error(404, "购物车商品不存在");
        }
        return Result.success(item);
    }

    @DeleteMapping("/{id}")
    public Result<Void> removeFromCart(@PathVariable Long id, HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        cartService.removeFromCart(id, userId);
        return Result.success(null);
    }

    @DeleteMapping
    public Result<Void> clearCart(HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        cartService.clearCart(userId);
        return Result.success(null);
    }

    @PostMapping("/checkout")
    public Result<Order> checkout(@Valid @RequestBody CartCheckoutRequest request, HttpServletRequest httpRequest) {
        Long userId = getCurrentUserId(httpRequest);
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        Order order = cartService.checkout(userId, 
            request.getReceiverName(), 
            request.getReceiverPhone(), 
            request.getReceiverAddress());
        return Result.success(order);
    }
}
