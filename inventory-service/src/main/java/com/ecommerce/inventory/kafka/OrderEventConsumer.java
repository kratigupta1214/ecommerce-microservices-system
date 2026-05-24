package com.ecommerce.inventory.kafka;

import com.ecommerce.inventory.event.OrderEvent;
import com.ecommerce.inventory.service.InventoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

    private final InventoryService inventoryService;

    public OrderEventConsumer(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @KafkaListener(topics = "${kafka.topic.order-events:order-events}", groupId = "${kafka.consumer.group-id:inventory-service-group}")
    public void consumeOrderEvent(OrderEvent event) {
        log.info("Received order event: type={}, orderNumber={}", event.getEventType(), event.getOrderNumber());

        if ("ORDER_CREATED".equals(event.getEventType())) {
            inventoryService.processOrderCreated(event);
        } else {
            log.warn("Unknown event type: {}", event.getEventType());
        }
    }
}
