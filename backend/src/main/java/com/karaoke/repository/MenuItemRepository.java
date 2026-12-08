package com.karaoke.repository;

import com.karaoke.entity.MenuItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    List<MenuItem> findByCategoryIdAndIsAvailable(Long categoryId, Boolean isAvailable);

    List<MenuItem> findByCategoryId(Long categoryId);

    List<MenuItem> findByIsAvailable(Boolean isAvailable);

    @Query("SELECT m FROM MenuItem m WHERE m.stockQuantity <= m.lowStockThreshold AND m.isAvailable = true")
    List<MenuItem> findLowStockItems();

    @Query("""
            SELECT m, SUM(oi.quantity) as total_qty
            FROM MenuItem m
            JOIN OrderItem oi ON oi.menuItem = m
            JOIN OrderSession os ON oi.orderSession = os
            JOIN Booking b ON os.booking = b
            WHERE b.createdAt BETWEEN :from AND :to
            GROUP BY m
            ORDER BY total_qty DESC
            """)
    Page<Object[]> findTopSellingItems(@Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable);
}
