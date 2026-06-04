package com.karaoke.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BookingRequest {
    @NotNull(message = "Room ID is required")
    private Long roomId;

    private Long customerId;

    @NotNull(message = "Start time is required")
    private LocalDateTime startTime;

    @NotNull(message = "End time is required")
    private LocalDateTime endTime;

    @Min(1)
    @Max(50)
    private Integer guestCount = 1;

    private String notes;
}
