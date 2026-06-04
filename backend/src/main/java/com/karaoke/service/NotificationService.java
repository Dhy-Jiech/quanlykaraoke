package com.karaoke.service;

import com.karaoke.entity.Notification;

public interface NotificationService {
    void createLowStockAlert(String itemName, int currentStock);

    void createOvertimeAlert(Long bookingId, String roomName, long minutesOvertime);

    void createSystemNotification(String title, String message);

    long countUnread();
}
