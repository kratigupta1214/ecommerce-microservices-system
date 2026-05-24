package com.ecommerce.order.kafka;

import com.ecommerce.order.event.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderEventProducer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventProducer.class);

    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;
    private final String topic;

    public OrderEventProducer(KafkaTemplate<String, OrderEvent> kafkaTemplate,
                              @Value("${kafka.topic.order-events:order-events}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publishOrderCreated(OrderEvent event) {
        log.info("Publishing order event to topic {}: orderNumber={}", topic, event.getOrderNumber());
        kafkaTemplate.send(topic, event.getOrderNumber(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish order event: {}", ex.getMessage());
                    } else {
                        log.info("Order event published successfully: offset={}",
                                result.getRecordMetadata().offset());
                    }
                });
    }
}
