package com.example.orderplatform.controller;

import com.example.orderplatform.domain.Order;
import com.example.orderplatform.dto.order.OrderItemResponse;
import com.example.orderplatform.dto.order.OrderResponse;
import com.example.orderplatform.service.OrderService;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    private OrderResponse mapOrder(Order order) {
        OrderResponse resp = new OrderResponse();
        resp.setId(order.getId());
        resp.setCustomerId(order.getCustomer().getId());
        resp.setCustomerName(order.getCustomer().getName());
        resp.setCustomerEmail(order.getCustomer().getEmail());
        resp.setCreatedByUserId(order.getCreatedBy().getId());
        resp.setStatus(order.getStatus());
        resp.setTotalAmount(order.getTotalAmount());
        resp.setCreatedAt(order.getCreatedAt());
        resp.setUpdatedAt(order.getUpdatedAt());
        resp.setItems(order.getItems().stream()
                .map(i -> new OrderItemResponse(
                        i.getId(),
                        i.getProductName(),
                        i.getQuantity(),
                        i.getUnitPrice()
                ))
                .collect(Collectors.toList()));
        return resp;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Page<OrderResponse> list(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {
        Page<Order> orders = orderService.getAllOrders(PageRequest.of(page, size));
        return orders.map(this::mapOrder);
    }
}
