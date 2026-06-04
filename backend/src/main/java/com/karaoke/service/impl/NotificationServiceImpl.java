package com.karaoke.service.impl;

import com.karaoke.entity.Notification;
import com.karaoke.repository.NotificationRepository;
import com.karaoke.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    @Override
    public void createLowStockAlert(String itemName, int currentStock) {
        Notification n = Notification.builder()
                .title("⚠️ Cảnh báo hàng thấp")
                .message(String.format("Mặt hàng '%s' chỉ còn %d trong kho.", itemName, currentStock))
                .type(Notification.NotificationType.LOW_STOCK)
                .isRead(false)
                .build();
        notificationRepository.save(n);
    }

    @Override
    public void createOvertimeAlert(Long bookingId, String roomName, long minutesOvertime) {
        Notification n = Notification.builder()
                .title("⏰ Quá giờ!")
                .message(String.format("%s đã quá giờ %d phút (Booking #%d). Vui lòng kiểm tra.", roomName,
                        minutesOvertime, bookingId))
                .type(Notification.NotificationType.OVERTIME)
                .isRead(false)
                .build();
        notificationRepository.save(n);
    }

    @Override
    public void createSystemNotification(String title, String message) {
        Notification n = Notification.builder()
                .title(title)
                .message(message)
                .type(Notification.NotificationType.SYSTEM)
                .isRead(false)
                .build();
        notificationRepository.save(n);
    }

    @Override
    public long countUnread() {
        return notificationRepository.countByIsRead(false);
    }
}
