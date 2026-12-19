package com.emptycart.user_service.dto;

import com.emptycart.user_service.domain.Address;
import com.emptycart.user_service.domain.AddressLabel;

import java.time.Instant;

public record AddressResponse(
        Long id,
        String fullName,
        String phone,
        String line1,
        String line2,
        String landmark,
        String city,
        String state,
        String postalCode,
        String country,
        AddressLabel label,
        boolean isDefault,
        Instant createdAt,
        Instant updatedAt
) {
    public static AddressResponse from(Address a) {
        return new AddressResponse(
                a.getId(),
                a.getFullName(),
                a.getPhone(),
                a.getLine1(),
                a.getLine2(),
                a.getLandmark(),
                a.getCity(),
                a.getState(),
                a.getPostalCode(),
                a.getCountry(),
                a.getLabel(),
                a.isDefault(),
                a.getCreatedAt(),
                a.getUpdatedAt()
        );
    }
}