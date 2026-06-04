package com.karaoke.repository;

import com.karaoke.entity.Invoice;
import com.karaoke.entity.Invoice.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Optional<Invoice> findByBookingId(Long bookingId);

    Page<Invoice> findByPaymentStatus(PaymentStatus status, Pageable pageable);

    Page<Invoice> findByPaidAtBetween(LocalDateTime from, LocalDateTime to, Pageable pageable);

    @Query("SELECT SUM(i.totalAmount) FROM Invoice i WHERE i.paymentStatus = 'PAID' AND i.paidAt BETWEEN :from AND :to")
    BigDecimal sumRevenueByDateRange(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query("SELECT COUNT(i) FROM Invoice i WHERE i.paymentStatus = 'PAID' AND i.paidAt >= :todayStart")
    long countPaidTodayFrom(@Param("todayStart") LocalDateTime todayStart);

    @Query("SELECT SUM(i.totalAmount) FROM Invoice i WHERE i.paymentStatus = 'PAID' AND i.paidAt >= :todayStart")
    BigDecimal sumRevenueTodayFrom(@Param("todayStart") LocalDateTime todayStart);
}
