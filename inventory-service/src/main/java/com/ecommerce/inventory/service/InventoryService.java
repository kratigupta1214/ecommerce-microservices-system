package com.ecommerce.inventory.service;

import com.ecommerce.inventory.dto.InventoryResponse;
import com.ecommerce.inventory.event.OrderEvent;
import com.ecommerce.inventory.event.OrderItemEvent;

import java.util.List;

public interface InventoryService {

    List<InventoryResponse> findAll();

    InventoryResponse findByProductId(Long productId);

    void processOrderCreated(OrderEvent event);
}
