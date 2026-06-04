package com.karaoke.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
public class CustomerRequest {
    @NotBlank(message = "Full name is required")
    @Size(max = 100)
    private String fullName;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^[0-9]{9,11}$", message = "Invalid phone number")
    private String phone;

    @Email(message = "Invalid email")
    private String email;

    private LocalDate birthday;
}
