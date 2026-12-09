package com.bookworm.dto;

import jakarta.validation.constraints.NotBlank;

public class AddressDTO {

    public record AddressRequest(
            @NotBlank(message = "Full name is required")
            String fullName,

            @NotBlank(message = "Phone number is required")
            String phone,

            @NotBlank(message = "Street address is required")
            String street,

            @NotBlank(message = "City is required")
            String city,

            @NotBlank(message = "State is required")
            String state,

            @NotBlank(message = "Zip code is required")
            String zipCode,

            String country,
            Boolean isDefault
    ) {}

    public record AddressResponse(
            Long id,
            String fullName,
            String phone,
            String street,
            String city,
            String state,
            String zipCode,
            String country,
            Boolean isDefault
    ) {}
}
