package com.example.orderplatform.repository;

import com.example.orderplatform.domain.Order;
import com.example.orderplatform.domain.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Page<Order> findByCreatedBy(User createdBy, Pageable pageable);
}
