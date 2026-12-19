package com.emptycart.user_service.service;

import com.emptycart.platform.commons.exception.BadRequestException;
import com.emptycart.platform.commons.exception.NotFoundException;
import com.emptycart.user_service.domain.Address;
import com.emptycart.user_service.domain.AddressLabel;
import com.emptycart.user_service.domain.User;
import com.emptycart.user_service.dto.AddressRequest;
import com.emptycart.user_service.dto.AddressResponse;
import com.emptycart.user_service.repository.AddressRepository;
import com.emptycart.user_service.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddressService {

    private static final int MAX_ADDRESSES_PER_USER = 10;

    private final AddressRepository addresses;
    private final UserRepository users;

    public AddressService(AddressRepository addresses, UserRepository users) {
        this.addresses = addresses;
        this.users = users;
    }

    @Transactional
    public AddressResponse create(Long userId, AddressRequest req) {
        User user = users.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));

        long activeCount = addresses.countByUserIdAndActiveTrue(userId);
        if (activeCount >= MAX_ADDRESSES_PER_USER) {
            throw new BadRequestException("Maximum of " + MAX_ADDRESSES_PER_USER + " saved addresses allowed");
        }

        boolean makeDefault = activeCount == 0 || Boolean.TRUE.equals(req.isDefault());
        if (makeDefault && activeCount > 0) {
            addresses.clearAllDefaults(userId);
        }

        Address address = new Address(
                user,
                req.fullName().trim(),
                req.phone().trim(),
                req.line1().trim(),
                trimOrNull(req.line2()),
                trimOrNull(req.landmark()),
                req.city().trim(),
                req.state().trim(),
                req.postalCode().trim(),
                normalizeCountry(req.country()),
                req.label() != null ? req.label() : AddressLabel.HOME,
                makeDefault
        );

        return AddressResponse.from(addresses.save(address));
    }

    @Transactional(readOnly = true)
    public List<AddressResponse> list(Long userId) {
        return addresses.findByUserIdAndActiveTrueOrderByIsDefaultDescIdDesc(userId)
                .stream()
                .map(AddressResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public AddressResponse get(Long userId, Long id) {
        return AddressResponse.from(findOwned(userId, id));
    }

    @Transactional
    public AddressResponse update(Long userId, Long id, AddressRequest req) {
        Address address = findOwned(userId, id);

        address.setFullName(req.fullName().trim());
        address.setPhone(req.phone().trim());
        address.setLine1(req.line1().trim());
        address.setLine2(trimOrNull(req.line2()));
        address.setLandmark(trimOrNull(req.landmark()));
        address.setCity(req.city().trim());
        address.setState(req.state().trim());
        address.setPostalCode(req.postalCode().trim());
        address.setCountry(normalizeCountry(req.country()));
        if (req.label() != null) {
            address.setLabel(req.label());
        }

        if (Boolean.TRUE.equals(req.isDefault())) {
            addresses.clearOtherDefaults(userId, id);
            address.setDefault(true);
        } else if (Boolean.FALSE.equals(req.isDefault()) && address.isDefault()) {
            addresses.findFirstByUserIdAndActiveTrueAndIdNotOrderByIdDesc(userId, id)
                    .ifPresent(other -> {
                        address.setDefault(false);
                        other.setDefault(true);
                        addresses.save(other);
                    });
        }

        return AddressResponse.from(addresses.save(address));
    }

    @Transactional
    public AddressResponse setDefault(Long userId, Long id) {
        Address address = findOwned(userId, id);
        if (!address.isDefault()) {
            addresses.clearOtherDefaults(userId, id);
            address.setDefault(true);
            address = addresses.save(address);
        }
        return AddressResponse.from(address);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Address address = findOwned(userId, id);
        boolean wasDefault = address.isDefault();
        address.setActive(false);
        address.setDefault(false);
        addresses.save(address);

        if (wasDefault) {
            addresses.findFirstByUserIdAndActiveTrueOrderByIdDesc(userId)
                    .ifPresent(next -> {
                        next.setDefault(true);
                        addresses.save(next);
                    });
        }
    }

    private Address findOwned(Long userId, Long id) {
        return addresses.findByIdAndUserIdAndActiveTrue(id, userId)
                .orElseThrow(() -> new NotFoundException("Address not found: " + id));
    }

    private static String trimOrNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static String normalizeCountry(String country) {
        String trimmed = trimOrNull(country);
        return trimmed != null ? trimmed : "India";
    }
}