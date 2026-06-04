package com.karaoke.controller;

import com.karaoke.dto.request.CustomerRequest;
import com.karaoke.dto.response.*;
import com.karaoke.service.impl.CustomerServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
@Tag(name = "Customers", description = "Customer and loyalty management")
@SecurityRequirement(name = "Bearer Authentication")
public class CustomerController {

    private final CustomerServiceImpl customerService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<CustomerResponse>>> search(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(customerService.search(search, page, size))));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(customerService.getById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CustomerResponse>> create(@Valid @RequestBody CustomerRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Customer created", customerService.create(req)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CustomerResponse>> update(@PathVariable Long id,
            @Valid @RequestBody CustomerRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Customer updated", customerService.update(id, req)));
    }

    @PostMapping("/{id}/redeem-points")
    @Operation(summary = "Redeem loyalty points for a customer")
    public ResponseEntity<ApiResponse<Integer>> redeemPoints(@PathVariable Long id,
            @RequestParam int points) {
        return ResponseEntity.ok(ApiResponse.ok("Points redeemed", customerService.redeemPoints(id, points)));
    }
}
