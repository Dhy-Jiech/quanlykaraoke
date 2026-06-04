package com.karaoke.dto.response;

import com.karaoke.entity.Room;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomResponse {
    private Long id;
    private String name;
    private Room.RoomType type;
    private Integer capacity;
    private BigDecimal hourlyRate;
    private Room.RoomStatus status;
    private String description;
    private String imageUrl;
    private LocalDateTime createdAt;
    // Live booking info (populated at runtime)
    private Long activeBookingId;
    private String currentCustomerName;
    private LocalDateTime bookingStartTime;
    private LocalDateTime bookingEndTime;
}
