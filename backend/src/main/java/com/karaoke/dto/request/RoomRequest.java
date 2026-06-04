package com.karaoke.dto.request;

import com.karaoke.entity.Room;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class RoomRequest {
    @NotBlank(message = "Room name is required")
    @Size(max = 100)
    private String name;

    @NotNull(message = "Room type is required")
    private Room.RoomType type;

    @NotNull
    @Min(1)
    @Max(200)
    private Integer capacity;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal hourlyRate;

    private String description;
    private String imageUrl;
}
