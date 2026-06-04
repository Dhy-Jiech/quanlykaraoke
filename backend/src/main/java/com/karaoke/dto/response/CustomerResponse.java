package com.karaoke.dto.response;

import com.karaoke.entity.Customer;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerResponse {
    private Long id;
    private String fullName;
    private String phone;
    private String email;
    private LocalDate birthday;
    private Integer loyaltyPoints;
    private Customer.MembershipTier membershipTier;
    private BigDecimal totalSpent;
    private LocalDateTime createdAt;
}
