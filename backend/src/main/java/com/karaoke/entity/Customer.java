package com.karaoke.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "customers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 20)
    private String phone;

    @Column(length = 150)
    private String email;

    private LocalDate birthday;

    @Column(name = "loyalty_points", nullable = false)
    private Integer loyaltyPoints = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "membership_tier", nullable = false, length = 20)
    private MembershipTier membershipTier = MembershipTier.BASIC;

    @Column(name = "total_spent", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalSpent = BigDecimal.ZERO;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (loyaltyPoints == null)
            loyaltyPoints = 0;
        if (totalSpent == null)
            totalSpent = BigDecimal.ZERO;
        if (membershipTier == null)
            membershipTier = MembershipTier.BASIC;
    }

    public enum MembershipTier {
        BASIC, SILVER, GOLD, DIAMOND;

        public double getDiscountRate() {
            return switch (this) {
                case BASIC -> 0.00;
                case SILVER -> 0.03;
                case GOLD -> 0.05;
                case DIAMOND -> 0.10;
            };
        }
    }
}
