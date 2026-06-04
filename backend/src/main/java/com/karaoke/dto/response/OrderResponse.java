package com.karaoke.dto.response;

import com.karaoke.entity.OrderSession;
import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private Long sessionId;
    private Long bookingId;
    private OrderSession.SessionStatus status;
    private List<OrderItemDetail> items;
    private BigDecimal total;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemDetail {
        private Long id;
        private Long menuItemId;
        private String menuItemName;
        private String unit;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal subtotal;
        private String note;
    }
}
