package com.karaoke.controller;

import com.karaoke.dto.request.OrderItemRequest;
import com.karaoke.dto.response.ApiResponse;
import com.karaoke.dto.response.OrderResponse;
import com.karaoke.service.impl.OrderServiceImpl;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Order management for active bookings")
@SecurityRequirement(name = "Bearer Authentication")
public class OrderController {

    private final OrderServiceImpl orderService;

    @GetMapping("/{bookingId}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrder(@PathVariable Long bookingId) {
        return ResponseEntity.ok(ApiResponse.ok(orderService.getOrder(bookingId)));
    }

    @PostMapping("/{bookingId}/items")
    public ResponseEntity<ApiResponse<OrderResponse>> addItem(@PathVariable Long bookingId,
            @Valid @RequestBody OrderItemRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Item added", orderService.addItem(bookingId, req)));
    }

    @PutMapping("/{bookingId}/items/{itemId}")
    public ResponseEntity<ApiResponse<OrderResponse>> updateItem(@PathVariable Long bookingId,
            @PathVariable Long itemId,
            @RequestParam int quantity) {
        return ResponseEntity.ok(ApiResponse.ok("Item updated", orderService.updateItem(bookingId, itemId, quantity)));
    }

    @DeleteMapping("/{bookingId}/items/{itemId}")
    public ResponseEntity<ApiResponse<OrderResponse>> removeItem(@PathVariable Long bookingId,
            @PathVariable Long itemId) {
        return ResponseEntity.ok(ApiResponse.ok("Item removed", orderService.removeItem(bookingId, itemId)));
    }
}
