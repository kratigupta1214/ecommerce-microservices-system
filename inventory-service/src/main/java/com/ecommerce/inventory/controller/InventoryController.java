package com.ecommerce.inventory.controller;

import com.ecommerce.inventory.dto.ApiResponse;
import com.ecommerce.inventory.dto.InventoryResponse;
import com.ecommerce.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    public ApiResponse<List<InventoryResponse>> list() {
        return ApiResponse.success(inventoryService.findAll());
    }

    @GetMapping("/product/{productId}")
    public ApiResponse<InventoryResponse> getByProduct(@PathVariable Long productId) {
        return ApiResponse.success(inventoryService.findByProductId(productId));
    }
}
