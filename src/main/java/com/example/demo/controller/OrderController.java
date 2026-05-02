package com.example.demo.controller;

import com.example.demo.dto.OrderCreateRequest;
import com.example.demo.dto.UserIdRequest;
import com.example.demo.model.Order;
import com.example.demo.model.OrderStatus;
import com.example.demo.model.Result;
import com.example.demo.service.OrderService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
@Validated
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/create")
    public Result<Order> createOrder(@Valid @RequestBody OrderCreateRequest request) {
        List<Long> productIds = request.getItems().stream()
            .map(OrderCreateRequest.OrderItemRequest::getProductId)
            .collect(Collectors.toList());

        List<Integer> quantities = request.getItems().stream()
            .map(item -> item.getQuantity() != null ? item.getQuantity() : 1)
            .collect(Collectors.toList());

        Order order = orderService.createOrder(
            request.getUserId(),
            productIds,
            quantities,
            request.getReceiverName(),
            request.getReceiverPhone(),
            request.getReceiverAddress()
        );
        return Result.success(order);
    }

    @GetMapping("/{id}")
    public Result<Order> getOrder(@PathVariable Long id) {
        return orderService.getOrderById(id)
            .map(Result::success)
            .orElse(Result.error(404, "订单不存在"));
    }

    @GetMapping("/no/{orderNo}")
    public Result<Order> getOrderByNo(@PathVariable String orderNo) {
        return orderService.getOrderByOrderNo(orderNo)
            .map(Result::success)
            .orElse(Result.error(404, "订单不存在"));
    }

    @GetMapping("/user/{userId}")
    public Result<List<Order>> getUserOrders(@PathVariable Long userId,
                               @RequestParam(required = false) String status) {
        List<Order> orders;
        if (status != null) {
            orders = orderService.getOrdersByUserIdAndStatus(userId, OrderStatus.valueOf(status));
        } else {
            orders = orderService.getOrdersByUserId(userId);
        }
        return Result.success(orders);
    }

    @GetMapping("/all")
    public Result<List<Order>> getAllOrders(@RequestParam(required = false) String status) {
        List<Order> orders;
        if (status != null) {
            orders = orderService.getOrdersByStatus(OrderStatus.valueOf(status));
        } else {
            orders = orderService.findAll();
        }
        return Result.success(orders);
    }

    @PutMapping("/{id}/pay")
    public Result<Order> payOrder(@PathVariable Long id, @Valid @RequestBody UserIdRequest request) {
        Order order = orderService.payOrder(id, request.getUserId());
        return Result.success(order);
    }

    @PutMapping("/{id}/ship")
    public Result<Order> shipOrder(@PathVariable Long id) {
        Order order = orderService.shipOrder(id);
        return Result.success(order);
    }

    @PutMapping("/{id}/complete")
    public Result<Order> completeOrder(@PathVariable Long id, @Valid @RequestBody UserIdRequest request) {
        Order order = orderService.completeOrder(id, request.getUserId());
        return Result.success(order);
    }

    @PutMapping("/{id}/cancel")
    public Result<Order> cancelOrder(@PathVariable Long id, @Valid @RequestBody UserIdRequest request) {
        boolean isAdmin = Boolean.TRUE.equals(request.getIsAdmin());
        Order order = orderService.cancelOrder(id, request.getUserId(), isAdmin);
        return Result.success(order);
    }
}
