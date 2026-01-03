package com.example.orderplatform.service;

import com.example.orderplatform.domain.*;
import com.example.orderplatform.dto.order.CreateOrderRequest;
import com.example.orderplatform.dto.order.OrderItemRequest;
import com.example.orderplatform.exception.ForbiddenException;
import com.example.orderplatform.exception.NotFoundException;
import com.example.orderplatform.repository.CustomerRepository;
import com.example.orderplatform.repository.OrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final CustomerRepository customerRepo;
    private final OrderRepository orderRepo;
    private final RabbitMQPublisher publisher;

    public OrderService(CustomerRepository customerRepo,
                        OrderRepository orderRepo,
                        RabbitMQPublisher publisher) {
        this.customerRepo = customerRepo;
        this.orderRepo = orderRepo;
        this.publisher = publisher;
    }

    public Order createOrder(CreateOrderRequest req, User currentUser) {
        Customer customer;
        if (req.getCustomerId() != null) {
            customer = customerRepo.findById(req.getCustomerId())
                    .orElseThrow(() -> new NotFoundException("Customer not found"));
        } else {
            customer = null;
            if (StringUtils.hasText(req.getCustomerEmail())) {
                customer = customerRepo.findByEmail(req.getCustomerEmail()).orElse(null);
            }
            if (customer == null) {
                customer = new Customer();
                customer.setName(req.getCustomerName());
                customer.setEmail(req.getCustomerEmail());
                customer.setPhone(req.getCustomerPhone());
                customerRepo.save(customer);
            }
        }

        Order order = new Order();
        order.setCustomer(customer);
        order.setCreatedBy(currentUser);
        order.setStatus(OrderStatus.NEW);

        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();
        for (OrderItemRequest itemReq : req.getItems()) {
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProductName(itemReq.getProductName());
            item.setQuantity(itemReq.getQuantity());
            item.setUnitPrice(itemReq.getUnitPrice());
            items.add(item);

            total = total.add(itemReq.getUnitPrice()
                    .multiply(BigDecimal.valueOf(itemReq.getQuantity())));
        }
        order.setItems(items);
        order.setTotalAmount(total);
        order.setCreatedAt(Instant.now());
        order.setUpdatedAt(Instant.now());

        Order saved = orderRepo.save(order);
        publisher.publishOrderCreated(saved);
        return saved;
    }

    public Order updateStatus(Long orderId, OrderStatus newStatus, User currentUser) {
        Order order = orderRepo.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found"));

        boolean isCreator = order.getCreatedBy().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        if (!isCreator && !isAdmin) {
            throw new ForbiddenException("Not allowed to update this order");
        }

        OrderStatus old = order.getStatus();
        order.setStatus(newStatus);
        order.setUpdatedAt(Instant.now());

        Order saved = orderRepo.save(order);
        publisher.publishOrderStatusChanged(saved, old, newStatus);

        return saved;
    }

    public Order getOrder(Long id, User currentUser) {
        Order order = orderRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found"));

        boolean isCreator = order.getCreatedBy().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        if (!isCreator && !isAdmin) {
            throw new ForbiddenException("Not allowed to view this order");
        }
        return order;
    }

    public Page<Order> getMyOrders(User currentUser, Pageable pageable) {
        return orderRepo.findByCreatedBy(currentUser, pageable);
    }

    public Page<Order> getAllOrders(Pageable pageable) {
        return orderRepo.findAll(pageable);
    }
}
