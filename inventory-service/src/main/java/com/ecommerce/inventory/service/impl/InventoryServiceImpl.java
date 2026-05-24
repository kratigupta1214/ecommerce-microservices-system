package com.ecommerce.inventory.service.impl;

import com.ecommerce.inventory.dto.InventoryResponse;
import com.ecommerce.inventory.entity.InventoryItem;
import com.ecommerce.inventory.event.OrderEvent;
import com.ecommerce.inventory.event.OrderItemEvent;
import com.ecommerce.inventory.exception.ResourceNotFoundException;
import com.ecommerce.inventory.repository.InventoryRepository;
import com.ecommerce.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private static final Logger log = LoggerFactory.getLogger(InventoryServiceImpl.class);

    private final InventoryRepository inventoryRepository;

    @Override
    public List<InventoryResponse> findAll() {
        return inventoryRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public InventoryResponse findByProductId(Long productId) {
        InventoryItem item = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product: " + productId));
        return toResponse(item);
    }

    @Override
    @Transactional
    public void processOrderCreated(OrderEvent event) {
        if (event.getItems() == null) {
            return;
        }
        for (OrderItemEvent line : event.getItems()) {
            inventoryRepository.findByProductId(line.getProductId()).ifPresentOrElse(item -> {
                int available = item.getAvailableQuantity();
                if (available < line.getQuantity()) {
                    log.warn("Insufficient inventory for product {}: need {}, have {}", line.getProductId(), line.getQuantity(), available);
                    return;
                }
                item.setReservedQuantity(item.getReservedQuantity() + line.getQuantity());
                item.setQuantity(item.getQuantity() - line.getQuantity());
                inventoryRepository.save(item);
                log.info("Reserved {} units for product {}", line.getQuantity(), line.getProductId());
            }, () -> log.warn("No inventory record for product {}", line.getProductId()));
        }
    }

    private InventoryResponse toResponse(InventoryItem item) {
        return InventoryResponse.builder()
                .id(item.getId())
                .productId(item.getProductId())
                .productName(item.getProductName())
                .sku(item.getSku())
                .quantity(item.getQuantity())
                .reservedQuantity(item.getReservedQuantity())
                .availableQuantity(item.getAvailableQuantity())
                .reorderLevel(item.getReorderLevel())
                .build();
    }
}
