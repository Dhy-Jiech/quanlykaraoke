package com.karaoke.dto.request;

import com.karaoke.entity.Invoice;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PaymentRequest {
    @NotNull(message = "Payment method is required")
    private Invoice.PaymentMethod paymentMethod;
    private String voucherCode;
    private Integer redeemPoints;
    private String notes;
}
