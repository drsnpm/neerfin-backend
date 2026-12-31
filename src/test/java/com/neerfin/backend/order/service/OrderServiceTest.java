package com.neerfin.backend.order.service;

import com.neerfin.backend.customer.address.repository.CustomerAddressRepository;
import com.neerfin.backend.customer.cart.repository.CartItemRepository;
import com.neerfin.backend.customer.cart.repository.CartRepository;
import com.neerfin.backend.delivery.serviceability.service.DeliveryServiceabilityService;
import com.neerfin.backend.inventory.repository.ProductInventoryTransactionRepository;
import com.neerfin.backend.order.entity.Order;
import com.neerfin.backend.order.enums.OrderStatus;
import com.neerfin.backend.order.enums.PaymentMethod;
import com.neerfin.backend.order.enums.PaymentStatus;
import com.neerfin.backend.order.repository.OrderRepository;
import com.neerfin.backend.product.repository.ProductRepository;
import com.neerfin.backend.user.entity.User;
import com.neerfin.backend.user.entity.UserRole;
import com.neerfin.backend.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class OrderServiceTest {
    private final UserRepository users = mock(UserRepository.class);
    private final CustomerAddressRepository addresses = mock(CustomerAddressRepository.class);
    private final CartRepository carts = mock(CartRepository.class);
    private final CartItemRepository cartItems = mock(CartItemRepository.class);
    private final ProductRepository products = mock(ProductRepository.class);
    private final ProductInventoryTransactionRepository inventoryTransactions =
            mock(ProductInventoryTransactionRepository.class);
    private final OrderRepository orders = mock(OrderRepository.class);
    private final DeliveryServiceabilityService delivery = mock(DeliveryServiceabilityService.class);
    private final OrderService service = new OrderService(
            users, addresses, carts, cartItems, products, inventoryTransactions, orders, delivery);
    private final User admin = new User();
    private Authentication authentication;

    @BeforeEach
    void setUp() {
        admin.setName("Admin");
        admin.setMobileNumber("1234567890");
        admin.setRole(UserRole.ADMIN);
        admin.setActive(true);

        authentication = mock(Authentication.class);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn(admin.getMobileNumber());
        when(users.findByMobileNumber(admin.getMobileNumber())).thenReturn(Optional.of(admin));
    }

    @Test
    void adminCanCancelPackedOrderWithoutRestoringStock() {
        assertCanCancelWithoutRestocking(
                OrderStatus.PACKED,
                "Cancelled by admin after packing; stock not restored.");
    }

    @Test
    void adminCanCancelOutForDeliveryOrderWithoutRestoringStock() {
        assertCanCancelWithoutRestocking(
                OrderStatus.OUT_FOR_DELIVERY,
                "Cancelled by admin after dispatch; stock not restored.");
    }

    @Test
    void adminCannotCancelDeliveredOrder() {
        Order order = orderWithStatus(OrderStatus.DELIVERED);
        when(orders.findByIdForUpdate(1L)).thenReturn(Optional.of(order));

        assertThrows(ResponseStatusException.class,
                () -> service.updateStatus(1L, OrderStatus.CANCELLED, authentication));

        assertEquals(OrderStatus.DELIVERED, order.getStatus());
        assertEquals(0, order.getStatusHistory().size());
        verifyNoInteractions(products, inventoryTransactions);
    }

    private void assertCanCancelWithoutRestocking(OrderStatus initialStatus, String expectedNote) {
        Order order = orderWithStatus(initialStatus);
        when(orders.findByIdForUpdate(1L)).thenReturn(Optional.of(order));

        service.updateStatus(1L, OrderStatus.CANCELLED, authentication);

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertEquals(expectedNote, order.getStatusHistory().get(0).getNote());
        verifyNoInteractions(products, inventoryTransactions);
    }

    private Order orderWithStatus(OrderStatus status) {
        Order order = new Order();
        order.setOrderNumber("NRF-TEST-ORDER");
        order.setStatus(status);
        order.setPaymentMethod(PaymentMethod.CASH_ON_DELIVERY);
        order.setPaymentStatus(PaymentStatus.PENDING);
        order.setCustomerName("Customer");
        order.setCustomerMobile("9876543210");
        order.setDeliveryAddress("1 Test Street");
        order.setDeliveryReceiverName("Customer");
        order.setDeliveryReceiverMobile("9876543210");
        order.setCity("Test City");
        order.setPostalCode("123456");
        order.setItemsSubtotal(new BigDecimal("100.00"));
        order.setDeliveryFee(new BigDecimal("10.00"));
        order.setTotalAmount(new BigDecimal("110.00"));
        return order;
    }
}
