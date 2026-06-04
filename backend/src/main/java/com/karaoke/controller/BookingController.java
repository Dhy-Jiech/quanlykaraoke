package com.karaoke.controller;

import com.karaoke.dto.request.BookingRequest;
import com.karaoke.dto.response.ApiResponse;
import com.karaoke.dto.response.BookingResponse;
import com.karaoke.service.impl.BookingServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Tag(name = "Bookings", description = "Booking lifecycle management")
@SecurityRequirement(name = "Bearer Authentication")
public class BookingController {

    private final BookingServiceImpl bookingService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getAll(
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(ApiResponse.ok(bookingService.getAll(status)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(bookingService.getById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','CASHIER')")
    @Operation(summary = "Create a new booking")
    public ResponseEntity<ApiResponse<BookingResponse>> create(@Valid @RequestBody BookingRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Booking created", bookingService.create(req)));
    }

    @PatchMapping("/{id}/checkin")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','CASHIER')")
    @Operation(summary = "Check in a booking")
    public ResponseEntity<ApiResponse<BookingResponse>> checkin(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Checked in", bookingService.checkin(id)));
    }

    @PatchMapping("/{id}/checkout")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','CASHIER')")
    @Operation(summary = "Check out a booking")
    public ResponseEntity<ApiResponse<BookingResponse>> checkout(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Checked out", bookingService.checkout(id)));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','CASHIER')")
    @Operation(summary = "Cancel a booking")
    public ResponseEntity<ApiResponse<BookingResponse>> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Booking cancelled", bookingService.cancel(id)));
    }
}
