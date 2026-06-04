package com.karaoke.repository;

import com.karaoke.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByOrderSessionId(Long orderSessionId);

    @Query("SELECT SUM(oi.unitPrice * oi.quantity) FROM OrderItem oi WHERE oi.orderSession.id = :sessionId")
    BigDecimal sumTotalBySessionId(@Param("sessionId") Long sessionId);

    @Query("SELECT SUM(oi.unitPrice * oi.quantity) FROM OrderItem oi WHERE oi.orderSession.booking.id = :bookingId")
    BigDecimal sumTotalByBookingId(@Param("bookingId") Long bookingId);
}
