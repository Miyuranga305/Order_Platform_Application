package com.example.orderplatform.service;

import com.example.orderplatform.config.RabbitMQConfig;
import com.example.orderplatform.domain.Order;
import com.example.orderplatform.domain.OrderStatus;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class RabbitMQPublisher {

    private final RabbitTemplate rabbitTemplate;

    public RabbitMQPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishOrderCreated(Order order) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("eventType", "ORDER_CREATED");
        msg.put("orderId", order.getId());
        msg.put("customerEmail", order.getCustomer().getEmail());
        msg.put("totalAmount", order.getTotalAmount());
        msg.put("createdAt", order.getCreatedAt().toString());

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                RabbitMQConfig.RK_ORDER_CREATED,
                msg
        );
    }

    public void publishOrderStatusChanged(Order order,
                                          OrderStatus oldStatus,
                                          OrderStatus newStatus) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("eventType", "ORDER_STATUS_CHANGED");
        msg.put("orderId", order.getId());
        msg.put("oldStatus", oldStatus.name());
        msg.put("newStatus", newStatus.name());
        msg.put("updatedAt", order.getUpdatedAt().toString());

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                RabbitMQConfig.RK_ORDER_STATUS_CHANGED,
                msg
        );
    }
}
