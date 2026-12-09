package com.bookworm.service;

import com.bookworm.dto.AddressDTO;
import com.bookworm.entity.Address;
import com.bookworm.entity.User;
import com.bookworm.exception.ResourceNotFoundException;
import com.bookworm.repository.AddressRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AddressService {

    private final AddressRepository addressRepository;

    public AddressService(AddressRepository addressRepository) {
        this.addressRepository = addressRepository;
    }

    @Transactional(readOnly = true)
    public List<AddressDTO.AddressResponse> getUserAddresses(User user) {
        return addressRepository.findByUserId(user.getId()).stream()
                .map(this::mapToResponse)
                .toList();
    }

    public AddressDTO.AddressResponse createAddress(User user, AddressDTO.AddressRequest request) {
        if (Boolean.TRUE.equals(request.isDefault())) {
            unsetExistingDefaults(user.getId());
        }

        Address address = new Address(
                user,
                request.fullName().trim(),
                request.phone().trim(),
                request.street().trim(),
                request.city().trim(),
                request.state().trim(),
                request.zipCode().trim(),
                request.country() != null ? request.country().trim() : "India",
                request.isDefault() != null ? request.isDefault() : false
        );

        address = addressRepository.save(address);
        return mapToResponse(address);
    }

    public AddressDTO.AddressResponse updateAddress(User user, Long addressId, AddressDTO.AddressRequest request) {
        Address address = addressRepository.findByIdAndUserId(addressId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        if (Boolean.TRUE.equals(request.isDefault())) {
            unsetExistingDefaults(user.getId());
        }

        address.setFullName(request.fullName().trim());
        address.setPhone(request.phone().trim());
        address.setStreet(request.street().trim());
        address.setCity(request.city().trim());
        address.setState(request.state().trim());
        address.setZipCode(request.zipCode().trim());
        if (request.country() != null) {
            address.setCountry(request.country().trim());
        }
        if (request.isDefault() != null) {
            address.setIsDefault(request.isDefault());
        }

        address = addressRepository.save(address);
        return mapToResponse(address);
    }

    public void deleteAddress(User user, Long addressId) {
        Address address = addressRepository.findByIdAndUserId(addressId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));
        addressRepository.delete(address);
    }

    private void unsetExistingDefaults(Long userId) {
        List<Address> addresses = addressRepository.findByUserId(userId);
        for (Address addr : addresses) {
            if (Boolean.TRUE.equals(addr.getIsDefault())) {
                addr.setIsDefault(false);
                addressRepository.save(addr);
            }
        }
    }

    private AddressDTO.AddressResponse mapToResponse(Address addr) {
        return new AddressDTO.AddressResponse(
                addr.getId(),
                addr.getFullName(),
                addr.getPhone(),
                addr.getStreet(),
                addr.getCity(),
                addr.getState(),
                addr.getZipCode(),
                addr.getCountry(),
                addr.getIsDefault()
        );
    }
}
