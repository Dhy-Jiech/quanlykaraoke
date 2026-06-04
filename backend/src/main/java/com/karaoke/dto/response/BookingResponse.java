package com.karaoke.dto.response;

import com.karaoke.entity.Booking;
import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponse {
    private Long id;
    private Long roomId;
    private String roomName;
    private Long customerId;
    private String customerName;
    private String customerPhone;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime actualEndTime;
    private Booking.BookingStatus status;
    private Integer guestCount;
    private String notes;
    private LocalDateTime createdAt;
}
