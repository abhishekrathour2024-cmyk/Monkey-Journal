package com.ApniCompany.MonkeyJournal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SignupRequest {

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 20,
            message = "Username must be between 3 and 20 characters")
    @Pattern(
            regexp = "^\\w+$",
            message = "Username can contain only letters, numbers and underscores"
    )
    private String username;


    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 64,
            message = "Password must be between 8 and 64 characters")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z0-9\\s]).+$",
            message = "Password must contain uppercase, lowercase, digit and special character"
    )
    private String password;
}