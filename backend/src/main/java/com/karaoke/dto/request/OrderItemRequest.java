package com.karaoke.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class OrderItemRequest {
    @NotNull(message = "Menu item ID is required")
    private Long menuItemId;

    @NotNull
    @Min(1)
    @Max(100)
    private Integer quantity;

    private String note;
}
