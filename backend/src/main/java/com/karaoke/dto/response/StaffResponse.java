package com.karaoke.dto.response;

import com.karaoke.entity.Staff;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StaffResponse {
    private Long id;
    private String username;
    private String fullName;
    private String phone;
    private Staff.Role role;
    private Staff.Shift shift;
    private BigDecimal salary;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
