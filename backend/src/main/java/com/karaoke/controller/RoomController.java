package com.karaoke.controller;

import com.karaoke.dto.request.RoomRequest;
import com.karaoke.dto.response.ApiResponse;
import com.karaoke.dto.response.RoomResponse;
import com.karaoke.entity.Room;
import com.karaoke.service.impl.RoomServiceImpl;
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
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
@Tag(name = "Rooms", description = "Room management endpoints")
@SecurityRequirement(name = "Bearer Authentication")
public class RoomController {

    private final RoomServiceImpl roomService;

    @GetMapping
    @Operation(summary = "Get all rooms with current status")
    public ResponseEntity<ApiResponse<List<RoomResponse>>> getAllRooms() {
        return ResponseEntity.ok(ApiResponse.ok(roomService.getAllRooms()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get room by ID")
    public ResponseEntity<ApiResponse<RoomResponse>> getRoom(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(roomService.getById(id)));
    }

    @GetMapping("/available")
    @Operation(summary = "Get available rooms")
    public ResponseEntity<ApiResponse<List<RoomResponse>>> getAvailableRooms() {
        return ResponseEntity.ok(ApiResponse.ok(roomService.getAvailableRooms()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Create a new room")
    public ResponseEntity<ApiResponse<RoomResponse>> createRoom(@Valid @RequestBody RoomRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Room created", roomService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Update room details")
    public ResponseEntity<ApiResponse<RoomResponse>> updateRoom(@PathVariable Long id,
            @Valid @RequestBody RoomRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Room updated", roomService.update(id, request)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','CASHIER')")
    @Operation(summary = "Update room status")
    public ResponseEntity<ApiResponse<RoomResponse>> updateStatus(@PathVariable Long id,
            @RequestParam Room.RoomStatus status) {
        return ResponseEntity.ok(ApiResponse.ok("Status updated", roomService.updateStatus(id, status)));
    }
}
