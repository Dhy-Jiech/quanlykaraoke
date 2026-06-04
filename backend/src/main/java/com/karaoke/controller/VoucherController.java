package com.karaoke.controller;

import com.karaoke.dto.response.ApiResponse;
import com.karaoke.entity.Voucher;
import com.karaoke.repository.VoucherRepository;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/vouchers")
@RequiredArgsConstructor
@Tag(name = "Vouchers", description = "Voucher management")
@SecurityRequirement(name = "Bearer Authentication")
public class VoucherController {

    private final VoucherRepository voucherRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Voucher>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(voucherRepository.findAll()));
    }
}
