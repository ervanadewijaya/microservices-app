package com.microservices.userservice.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CreateUserRequest {

    @NotBlank(message = "KTP number is required")
    @Pattern(regexp = "^[0-9]{16}$", message = "KTP number must be exactly 16 digits")
    private String ktpNumber;

    @NotBlank(message = "Full name is required")
    @Pattern(regexp = "^[a-zA-Z\\s]+$", message = "Full name cannot contain numbers")
    @Size(max = 255, message = "Full name max 255 characters")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(
            regexp = "^(\\+62|08)[0-9]{7,11}$",
            message = "Phone number must start with +62 or 08, no dashes, max 13 digits"
    )
    private String phoneNumber;

    @NotNull(message = "Age is required")
    @Min(value = 17, message = "Minimum age is 17")
    @Max(value = 100, message = "Maximum age is 100")
    private Integer age;

    @NotBlank(message = "Address is required")
    @Size(max = 255, message = "Address max 255 characters")
    private String address;

    @NotEmpty(message = "At least one product must be selected")
    private List<Long> productIds;
}
