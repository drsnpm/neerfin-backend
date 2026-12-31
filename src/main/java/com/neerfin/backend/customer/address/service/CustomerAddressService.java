package com.neerfin.backend.customer.address.service;

import com.neerfin.backend.customer.address.dto.CustomerAddressRequest;
import com.neerfin.backend.customer.address.dto.CustomerAddressResponse;
import com.neerfin.backend.customer.address.entity.CustomerAddress;
import com.neerfin.backend.customer.address.mapper.CustomerAddressMapper;
import com.neerfin.backend.customer.address.repository.CustomerAddressRepository;
import com.neerfin.backend.exception.ResourceNotFoundException;
import com.neerfin.backend.user.entity.User;
import com.neerfin.backend.user.entity.UserRole;
import com.neerfin.backend.user.repository.UserRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CustomerAddressService {

    private final CustomerAddressRepository addressRepository;
    private final UserRepository userRepository;
    private final EntityManager entityManager;

    public CustomerAddressService(
            CustomerAddressRepository addressRepository,
            UserRepository userRepository,
            EntityManager entityManager
    ) {
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public CustomerAddressResponse addAddress(
            String mobileNumber,
            CustomerAddressRequest request
    ) {
        User customer = lockActiveCustomer(mobileNumber);

        validateCoordinates(request.latitude(), request.longitude());

        boolean firstAddress =
                !addressRepository.existsByCustomerId(customer.getId());

        CustomerAddress address = new CustomerAddress();
        address.setCustomer(customer);

        applyAddressDetails(address, request);

        address.setDefaultAddress(firstAddress);

        CustomerAddress saved = addressRepository.saveAndFlush(address);

        return CustomerAddressMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<CustomerAddressResponse> getMyAddresses(String mobileNumber) {

        User customer = findActiveCustomer(mobileNumber);

        return addressRepository
                .findAllByCustomerIdOrderByDefaultAddressDescCreatedAtDesc(
                        customer.getId()
                )
                .stream()
                .map(CustomerAddressMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerAddressResponse getMyAddressById(
            String mobileNumber,
            Long addressId
    ) {
        User customer = findActiveCustomer(mobileNumber);

        CustomerAddress address =
                findCustomerAddress(addressId, customer.getId());

        return CustomerAddressMapper.toResponse(address);
    }

    @Transactional
    public CustomerAddressResponse updateAddress(
            String mobileNumber,
            Long addressId,
            CustomerAddressRequest request
    ) {
        User customer = lockActiveCustomer(mobileNumber);

        CustomerAddress address =
                findCustomerAddress(addressId, customer.getId());

        validateCoordinates(request.latitude(), request.longitude());

        applyAddressDetails(address, request);

        CustomerAddress saved = addressRepository.saveAndFlush(address);

        return CustomerAddressMapper.toResponse(saved);
    }

    @Transactional
    public void deleteAddress(String mobileNumber, Long addressId) {

        User customer = lockActiveCustomer(mobileNumber);

        CustomerAddress address =
                findCustomerAddress(addressId, customer.getId());

        boolean wasDefault = address.isDefaultAddress();

        addressRepository.delete(address);
        addressRepository.flush();

        if (wasDefault) {

            List<CustomerAddress> remainingAddresses =
                    addressRepository
                            .findAllByCustomerIdOrderByDefaultAddressDescCreatedAtDesc(
                                    customer.getId()
                            );

            if (!remainingAddresses.isEmpty()) {
                CustomerAddress newDefault = remainingAddresses.get(0);

                newDefault.setDefaultAddress(true);

                addressRepository.saveAndFlush(newDefault);
            }
        }
    }

    @Transactional
    public CustomerAddressResponse setDefaultAddress(
            String mobileNumber,
            Long addressId
    ) {
        User customer = lockActiveCustomer(mobileNumber);

        CustomerAddress selectedAddress =
                findCustomerAddress(addressId, customer.getId());

        List<CustomerAddress> addresses =
                addressRepository
                        .findAllByCustomerIdOrderByDefaultAddressDescCreatedAtDesc(
                                customer.getId()
                        );

        // Clear the existing default before setting another one.
        for (CustomerAddress address : addresses) {
            address.setDefaultAddress(false);
        }

        addressRepository.saveAllAndFlush(addresses);

        selectedAddress.setDefaultAddress(true);

        CustomerAddress saved =
                addressRepository.saveAndFlush(selectedAddress);

        return CustomerAddressMapper.toResponse(saved);
    }

    private User findActiveCustomer(String mobileNumber) {

        User customer = userRepository
                .findByMobileNumber(mobileNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer account not found."
                        )
                );

        validateCustomer(customer);

        return customer;
    }

    private User lockActiveCustomer(String mobileNumber) {

        User customer = findActiveCustomer(mobileNumber);

        entityManager.lock(
                customer,
                LockModeType.PESSIMISTIC_WRITE
        );

        validateCustomer(customer);

        return customer;
    }

    private void validateCustomer(User customer) {

        if (customer.getRole() != UserRole.CUSTOMER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Customer access required."
            );
        }

        if (!customer.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Customer account is inactive."
            );
        }
    }

    private CustomerAddress findCustomerAddress(
            Long addressId,
            Long customerId
    ) {
        if (addressId == null || addressId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid address ID."
            );
        }

        return addressRepository
                .findByIdAndCustomerId(addressId, customerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Address not found.")
                );
    }

    private void applyAddressDetails(
            CustomerAddress address,
            CustomerAddressRequest request
    ) {
        address.setFullAddress(request.fullAddress().trim());
        address.setCity(request.city().trim());
        address.setPostalCode(request.postalCode().trim());

        address.setReceiverName(request.receiverName().trim());
        address.setReceiverMobile(request.receiverMobile().trim());

        address.setLatitude(request.latitude());
        address.setLongitude(request.longitude());
    }

    private void validateCoordinates(
            BigDecimal latitude,
            BigDecimal longitude
    ) {
        if ((latitude == null) != (longitude == null)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Latitude and longitude must be provided together."
            );
        }
    }
}