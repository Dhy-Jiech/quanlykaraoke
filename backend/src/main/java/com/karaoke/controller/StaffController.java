package com.karaoke.controller;

import com.karaoke.dto.request.StaffRequest;
import com.karaoke.dto.response.ApiResponse;
import com.karaoke.dto.response.StaffResponse;
import com.karaoke.service.impl.StaffServiceImpl;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
@Tag(name = "Staff", description = "Staff account management (ADMIN only)")
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasRole('ADMIN')")
public class StaffController {

    private final StaffServiceImpl staffService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<StaffResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(staffService.getAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StaffResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(staffService.getById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<StaffResponse>> create(@Valid @RequestBody StaffRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Staff created", staffService.create(req)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<StaffResponse>> update(@PathVariable Long id,
            @Valid @RequestBody StaffRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Staff updated", staffService.update(id, req)));
    }

    @PatchMapping("/{id}/toggle-status")
    public ResponseEntity<ApiResponse<StaffResponse>> toggleActive(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Status toggled", staffService.toggleActive(id)));
    }
}
