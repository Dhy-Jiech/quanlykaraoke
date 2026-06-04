package com.karaoke.dto.request;

import com.karaoke.entity.Staff;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class StaffRequest {
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50)
    private String username;

    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password; // nullable on update

    @NotBlank(message = "Full name is required")
    @Size(max = 100)
    private String fullName;

    @Pattern(regexp = "^[0-9]{9,11}$", message = "Invalid phone number")
    private String phone;

    @NotNull(message = "Role is required")
    private Staff.Role role;

    private Staff.Shift shift;

    @DecimalMin("0.0")
    private BigDecimal salary;
}
