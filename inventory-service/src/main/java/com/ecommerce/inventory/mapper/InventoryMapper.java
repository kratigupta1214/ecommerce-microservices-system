package com.ecommerce.inventory.mapper;

import com.ecommerce.inventory.dto.response.InventoryResponse;
import com.ecommerce.inventory.entity.InventoryItem;

public final class InventoryMapper {

    private InventoryMapper() {
    }

    public static InventoryResponse toResponse(InventoryItem item) {
        return InventoryResponse.builder()
                .id(item.getId())
                .productId(item.getProductId())
                .productName(item.getProductName())
                .sku(item.getSku())
                .quantity(item.getQuantity())
                .reservedQuantity(item.getReservedQuantity())
                .availableQuantity(item.getAvailableQuantity())
                .reorderLevel(item.getReorderLevel())
                .lowStock(item.getAvailableQuantity() <= item.getReorderLevel())
                .updatedAt(item.getUpdatedAt())
                .build();
    }
}
