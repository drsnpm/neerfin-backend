package com.neerfin.backend.customer.checkout.service;

import com.neerfin.backend.customer.address.entity.CustomerAddress;
import com.neerfin.backend.customer.address.repository.CustomerAddressRepository;

import com.neerfin.backend.customer.cart.dto.CartResponse;
import com.neerfin.backend.customer.cart.entity.Cart;
import com.neerfin.backend.customer.cart.entity.CartItem;
import com.neerfin.backend.customer.cart.mapper.CartMapper;
import com.neerfin.backend.customer.cart.repository.CartItemRepository;
import com.neerfin.backend.customer.cart.repository.CartRepository;

import com.neerfin.backend.customer.checkout.dto.CheckoutSummaryResponse;

import com.neerfin.backend.delivery.serviceability.dto.DeliveryCheckResponse;
import com.neerfin.backend.delivery.serviceability.service.DeliveryServiceabilityService;

import com.neerfin.backend.user.entity.User;
import com.neerfin.backend.user.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class CheckoutService {

    private final UserRepository userRepository;
    private final CustomerAddressRepository addressRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final DeliveryServiceabilityService deliveryServiceabilityService;

    public CheckoutService(
            UserRepository userRepository,
            CustomerAddressRepository addressRepository,
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            DeliveryServiceabilityService deliveryServiceabilityService
    ) {
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.deliveryServiceabilityService = deliveryServiceabilityService;
    }

    @Transactional(readOnly = true)
    public CheckoutSummaryResponse getCheckoutSummary(
            Long addressId,
            Authentication authentication
    ) {

        // 1. Identify authenticated customer
        User customer = userRepository
                .findByMobileNumber(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Customer account not found."
                ));

        // 2. Verify address belongs to this customer
        CustomerAddress address = addressRepository
                .findByIdAndCustomerId(addressId, customer.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Delivery address not found."
                ));

        // 3. Check delivery serviceability
        DeliveryCheckResponse deliveryCheck =
                deliveryServiceabilityService.checkDelivery(
                        address.getPostalCode()
                );

        if (!deliveryCheck.isServiceable()) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Delivery is not available at the selected address."
            );
        }

        // 4. Get customer's cart
        Cart cart = cartRepository
                .findByCustomer_Id(customer.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Your cart is empty."
                ));

        // 5. Get latest cart items with product and cutting information
        List<CartItem> cartItems =
                cartItemRepository.findAllForCart(cart.getId());

        if (cartItems.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Your cart is empty."
            );
        }

        // 6. Reuse existing cart pricing calculation
        CartResponse cartResponse =
                CartMapper.toResponse(cart, cartItems);

        BigDecimal itemsSubtotal = cartResponse.subtotal()
                .setScale(2, RoundingMode.HALF_UP);

        // 7. Calculate delivery fee
        BigDecimal deliveryFee =
                DeliveryFeePolicy.calculate(itemsSubtotal);

        // 8. Calculate final amount
        BigDecimal totalAmount = itemsSubtotal
                .add(deliveryFee)
                .setScale(2, RoundingMode.HALF_UP);

        // 9. Return checkout summary
        return new CheckoutSummaryResponse(
                address.getId(),
                address.getFullAddress(),
                address.getCity(),
                address.getPostalCode(),
                address.getReceiverName(),
                address.getReceiverMobile(),
                address.getLatitude(),
                address.getLongitude(),
                cartResponse.items(),
                itemsSubtotal,
                deliveryFee,
                totalAmount
        );
    }
}