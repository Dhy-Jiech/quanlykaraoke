package com.karaoke.repository;

import com.karaoke.entity.Booking;
import com.karaoke.entity.Booking.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByRoomIdAndStatus(Long roomId, BookingStatus status);

    List<Booking> findByStatus(BookingStatus status);

    List<Booking> findByRoomIdAndStatusIn(Long roomId, List<BookingStatus> statuses);

    Page<Booking> findByStatusAndStartTimeBetween(BookingStatus status, LocalDateTime from, LocalDateTime to,
            Pageable pageable);

    @Query("SELECT b FROM Booking b WHERE b.room.id = :roomId AND b.status = 'ACTIVE'")
    Optional<Booking> findActiveByRoomId(@Param("roomId") Long roomId);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.status = 'ACTIVE'")
    long countActiveBookings();

    @Query("SELECT b FROM Booking b WHERE b.status IN ('PENDING','ACTIVE') AND b.startTime < :now AND b.endTime > :now")
    List<Booking> findCurrentActiveBookings(@Param("now") LocalDateTime now);

    @Query("SELECT b FROM Booking b WHERE b.customer.id = :customerId ORDER BY b.createdAt DESC")
    Page<Booking> findByCustomerId(@Param("customerId") Long customerId, Pageable pageable);

    @Query("SELECT COUNT(b) > 0 FROM Booking b WHERE b.room.id = :roomId AND b.status IN ('PENDING','ACTIVE') AND b.startTime < :endTime AND b.endTime > :startTime")
    boolean existsOverlappingBooking(@Param("roomId") Long roomId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
}
