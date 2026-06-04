package com.karaoke.controller;

import com.karaoke.dto.response.ApiResponse;
import com.karaoke.dto.response.PageResponse;
import com.karaoke.entity.InventoryTransaction;
import com.karaoke.entity.MenuItem;
import com.karaoke.repository.InventoryTransactionRepository;
import com.karaoke.repository.MenuItemRepository;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Tag(name = "Inventory", description = "Inventory management and stock alerts")
@SecurityRequirement(name = "Bearer Authentication")
public class InventoryController {

    private final InventoryTransactionRepository inventoryRepository;
    private final MenuItemRepository menuItemRepository;

    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse<PageResponse<InventoryTransaction>>> getTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                inventoryRepository.findAll(PageRequest.of(page, size)))));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<List<MenuItem>>> getLowStock() {
        return ResponseEntity.ok(ApiResponse.ok(menuItemRepository.findLowStockItems()));
    }
}
