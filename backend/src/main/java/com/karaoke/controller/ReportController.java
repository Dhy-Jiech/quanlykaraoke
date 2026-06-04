package com.karaoke.controller;

import com.karaoke.dto.response.ApiResponse;
import com.karaoke.dto.response.PageResponse;
import com.karaoke.entity.Customer;
import com.karaoke.repository.CustomerRepository;
import com.karaoke.repository.InvoiceRepository;
import com.karaoke.repository.MenuItemRepository;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Tag(name = "Reports", description = "Business reports and analytics")
@SecurityRequirement(name = "Bearer Authentication")
public class ReportController {

    private final InvoiceRepository invoiceRepository;
    private final MenuItemRepository menuItemRepository;
    private final CustomerRepository customerRepository;

    @GetMapping("/revenue")
    public ResponseEntity<ApiResponse<BigDecimal>> getRevenue(
            @RequestParam LocalDateTime from,
            @RequestParam LocalDateTime to) {
        BigDecimal revenue = invoiceRepository.sumRevenueByDateRange(from, to);
        return ResponseEntity.ok(ApiResponse.ok(revenue != null ? revenue : BigDecimal.ZERO));
    }

    @GetMapping("/menu/top-selling")
    public ResponseEntity<ApiResponse<PageResponse<Object[]>>> getTopSellingItems(
            @RequestParam LocalDateTime from,
            @RequestParam LocalDateTime to,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                menuItemRepository.findTopSellingItems(from, to, PageRequest.of(0, limit)))));
    }

    @GetMapping("/customers/top")
    public ResponseEntity<ApiResponse<PageResponse<Customer>>> getTopCustomers(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                customerRepository.findTopCustomers(PageRequest.of(0, limit)))));
    }
}
