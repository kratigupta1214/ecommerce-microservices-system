package com.ecommerce.inventory.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderEvent {

    private String eventType;
    private Long orderId;
    private String orderNumber;
    private String username;
    private BigDecimal totalAmount;
    private List<OrderItemEvent> items;
    private LocalDateTime timestamp;
}
