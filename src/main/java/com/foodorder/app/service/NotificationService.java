package com.foodorder.app.service;

import com.foodorder.app.dto.notification.OrderStatusNotification;
import com.foodorder.app.entity.enums.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    public void publishOrderStatusUpdate(Long orderId, OrderStatus status) {
        OrderStatusNotification notification = OrderStatusNotification.of(orderId, status);
        messagingTemplate.convertAndSend("/topic/orders/" + orderId, notification);
        messagingTemplate.convertAndSend("/topic/orders", notification);
    }
}
