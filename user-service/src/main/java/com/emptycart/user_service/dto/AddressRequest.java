package com.emptycart.user_service.dto;

import com.emptycart.user_service.domain.AddressLabel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AddressRequest(
        @NotBlank @Size(max = 100) String fullName,
        @NotBlank @Pattern(regexp = "^[6-9]\\d{9}$", message = "Phone must be a valid 10-digit Indian mobile number") String phone,
        @NotBlank @Size(max = 200) String line1,
        @Size(max = 200) String line2,
        @Size(max = 150) String landmark,
        @NotBlank @Size(max = 100) String city,
        @NotBlank @Size(max = 100) String state,
        @NotBlank @Pattern(regexp = "^\\d{6}$", message = "Postal code must be a valid 6-digit Indian pincode") String postalCode,
        @Size(max = 60) String country,
        AddressLabel label,
        Boolean isDefault
) {}