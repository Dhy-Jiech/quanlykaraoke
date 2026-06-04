package com.karaoke.repository;

import com.karaoke.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    Page<Notification> findByTargetStaffIdAndIsReadOrderByCreatedAtDesc(Long staffId, Boolean isRead,
            Pageable pageable);

    Page<Notification> findByTargetStaffIdOrderByCreatedAtDesc(Long staffId, Pageable pageable);

    long countByTargetStaffIdAndIsRead(Long staffId, Boolean isRead);

    long countByIsRead(Boolean isRead);
}
