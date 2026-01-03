package com.example.orderplatform.controller;

import com.example.orderplatform.domain.Order;
import com.example.orderplatform.domain.User;
import com.example.orderplatform.dto.order.OrderResponse;
import com.example.orderplatform.dto.order.OrderItemResponse;
import com.example.orderplatform.dto.order.CreateOrderRequest;
import com.example.orderplatform.dto.order.UpdateOrderStatusRequest;
import com.example.orderplatform.repository.UserRepository;
import com.example.orderplatform.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserRepository userRepo;

    public OrderController(OrderService orderService,
                           UserRepository userRepo) {
        this.orderService = orderService;
        this.userRepo = userRepo;
    }

    private User getCurrentUser(Authentication auth) {
        String email = auth.getName();
        return userRepo.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found: " + email
                ));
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

    @PostMapping
    public OrderResponse create(@Valid @RequestBody CreateOrderRequest req, Authentication auth) {
        User currentUser = getCurrentUser(auth);
        Order order = orderService.createOrder(req, currentUser);
        return mapOrder(order);
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable("id") Long id,
                             @Valid @RequestBody UpdateOrderStatusRequest req,
                             Authentication auth) {
        User currentUser = getCurrentUser(auth);
        Order order = orderService.getOrder(id, currentUser);
        return mapOrder(order);
    }

    @GetMapping("/my")
    public Page<OrderResponse> myOrders(Authentication auth,
                                        @RequestParam(name="page", defaultValue="0") int page,
                                        @RequestParam(name="size", defaultValue="20") int size) {

        User currentUser = getCurrentUser(auth);
        Page<Order> orders = orderService.getMyOrders(currentUser, PageRequest.of(page, size));
        return orders.map(this::mapOrder);
    }

    @PatchMapping("/{id}/status")
    public OrderResponse updateStatus(@PathVariable("id") Long id,
                                      @Valid @RequestBody UpdateOrderStatusRequest req,
                                      Authentication auth) {
        User currentUser = getCurrentUser(auth);
        Order order = orderService.updateStatus(id, req.getStatus(), currentUser);
        return mapOrder(order);
    }
}