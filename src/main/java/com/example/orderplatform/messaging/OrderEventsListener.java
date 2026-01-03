package com.example.orderplatform.messaging;

import com.example.orderplatform.domain.NotificationLog;
import com.example.orderplatform.repository.NotificationLogRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

import static com.example.orderplatform.config.RabbitMQConfig.QUEUE_NOTIFICATIONS;

@Component
public class OrderEventsListener {

    private static final Logger log = LoggerFactory.getLogger(OrderEventsListener.class);

    private final NotificationLogRepository notificationRepo;
    private final ObjectMapper objectMapper;

    public OrderEventsListener(NotificationLogRepository notificationRepo, ObjectMapper objectMapper) {
        this.notificationRepo = notificationRepo;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = QUEUE_NOTIFICATIONS)
    public void handleOrderEvent(Map<String, Object> message) throws Exception {
        String eventType = (String) message.get("eventType");
        Object orderIdObj = message.get("orderId");
        Long orderId = orderIdObj != null ? Long.valueOf(orderIdObj.toString()) : null;

        log.info("Received event {} for order {}", eventType, orderId);

        if ("ORDER_CREATED".equals(eventType)) {
            String customerEmail = (String) message.get("customerEmail");
            log.info("Sending ORDER_CREATED email to {} for order {}", customerEmail, orderId);
        } else if ("ORDER_STATUS_CHANGED".equals(eventType)) {
            log.info("Sending ORDER_STATUS_CHANGED notification for order {}", orderId);
        }

        NotificationLog logEntity = new NotificationLog();
        logEntity.setEventType(eventType);
        logEntity.setOrderId(orderId);
        logEntity.setPayload(objectMapper.writeValueAsString(message));
        logEntity.setStatus("SUCCESS");

        notificationRepo.save(logEntity);
    }
}
