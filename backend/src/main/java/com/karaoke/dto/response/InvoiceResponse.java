package com.karaoke.dto.response;

import com.karaoke.entity.Invoice;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceResponse {
    private Long id;
    private Long bookingId;
    private BigDecimal roomCharge;
    private BigDecimal foodCharge;
    private BigDecimal discountAmount;
    private BigDecimal loyaltyDiscount;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private Invoice.PaymentMethod paymentMethod;
    private Invoice.PaymentStatus paymentStatus;
    private String voucherCode;
    private LocalDateTime paidAt;
    private String notes;
}
