package com.karaoke.controller;

import com.karaoke.dto.response.ApiResponse;
import com.karaoke.repository.BookingRepository;
import com.karaoke.repository.InvoiceRepository;
import com.karaoke.repository.RoomRepository;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Dashboard summary KPIs")
@SecurityRequirement(name = "Bearer Authentication")
public class DashboardController {

    private final InvoiceRepository invoiceRepository;
    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSummary() {
        Map<String, Object> summary = new HashMap<>();

        BigDecimal todayRevenue = invoiceRepository.sumRevenueTodayFrom(LocalDate.now().atStartOfDay());
        summary.put("todayRevenue", todayRevenue != null ? todayRevenue : BigDecimal.ZERO);

        summary.put("activeRooms", bookingRepository.countActiveBookings());
        summary.put("paidInvoicesToday", invoiceRepository.countPaidTodayFrom(LocalDate.now().atStartOfDay()));
        summary.put("availableRooms", roomRepository.countByStatus(com.karaoke.entity.Room.RoomStatus.AVAILABLE));

        return ResponseEntity.ok(ApiResponse.ok(summary));
    }
}
