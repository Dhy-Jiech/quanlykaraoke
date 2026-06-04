package com.karaoke.controller;

import com.karaoke.dto.response.ApiResponse;
import com.karaoke.entity.Equipment;
import com.karaoke.repository.EquipmentRepository;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/equipment")
@RequiredArgsConstructor
@Tag(name = "Equipment", description = "Equipment management")
@SecurityRequirement(name = "Bearer Authentication")
public class EquipmentController {

    private final EquipmentRepository equipmentRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Equipment>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(equipmentRepository.findAll()));
    }

    @GetMapping("/needs-maintenance")
    public ResponseEntity<ApiResponse<List<Equipment>>> getNeedsMaintenance() {
        return ResponseEntity
                .ok(ApiResponse.ok(equipmentRepository.findByStatusNot(Equipment.EquipmentStatus.WORKING)));
    }
}
