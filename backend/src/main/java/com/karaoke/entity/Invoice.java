package com.karaoke.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "invoices")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "room_charge", nullable = false, precision = 15, scale = 2)
    private BigDecimal roomCharge = BigDecimal.ZERO;

    @Column(name = "food_charge", nullable = false, precision = 15, scale = 2)
    private BigDecimal foodCharge = BigDecimal.ZERO;

    @Column(name = "discount_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "tax_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;

    @Column(name = "total_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", length = 20)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 20)
    private PaymentStatus paymentStatus;

    @Column(name = "voucher_code", length = 50)
    private String voucherCode;

    @Column(name = "loyalty_discount", nullable = false, precision = 15, scale = 2)
    private BigDecimal loyaltyDiscount = BigDecimal.ZERO;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private Staff createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (paymentStatus == null)
            paymentStatus = PaymentStatus.PENDING;
        if (roomCharge == null)
            roomCharge = BigDecimal.ZERO;
        if (foodCharge == null)
            foodCharge = BigDecimal.ZERO;
        if (discountAmount == null)
            discountAmount = BigDecimal.ZERO;
        if (taxAmount == null)
            taxAmount = BigDecimal.ZERO;
        if (totalAmount == null)
            totalAmount = BigDecimal.ZERO;
        if (loyaltyDiscount == null)
            loyaltyDiscount = BigDecimal.ZERO;
    }

    public enum PaymentMethod {
        CASH, TRANSFER, MOMO, VNPAY, ZALOPAY
    }

    public enum PaymentStatus {
        PENDING, PAID, REFUNDED
    }
}
