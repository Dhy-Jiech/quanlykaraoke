package com.karaoke.repository;

import com.karaoke.entity.OrderSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface OrderSessionRepository extends JpaRepository<OrderSession, Long> {
    Optional<OrderSession> findByBookingIdAndStatus(Long bookingId, OrderSession.SessionStatus status);

    boolean existsByBookingIdAndStatus(Long bookingId, OrderSession.SessionStatus status);
}
