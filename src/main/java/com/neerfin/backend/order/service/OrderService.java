
package com.neerfin.backend.order.service;

import com.neerfin.backend.customer.address.entity.CustomerAddress;
import com.neerfin.backend.customer.address.repository.CustomerAddressRepository;
import com.neerfin.backend.customer.cart.entity.Cart;
import com.neerfin.backend.customer.cart.entity.CartItem;
import com.neerfin.backend.customer.cart.repository.CartItemRepository;
import com.neerfin.backend.customer.cart.repository.CartRepository;
import com.neerfin.backend.customer.checkout.service.DeliveryFeePolicy;
import com.neerfin.backend.delivery.serviceability.service.DeliveryServiceabilityService;
import com.neerfin.backend.exception.ResourceNotFoundException;
import com.neerfin.backend.inventory.entity.ProductInventoryTransaction;
import com.neerfin.backend.inventory.enums.InventoryTransactionType;
import com.neerfin.backend.inventory.repository.ProductInventoryTransactionRepository;
import com.neerfin.backend.order.dto.OrderCreateRequest;
import com.neerfin.backend.order.dto.OrderPageResponse;
import com.neerfin.backend.order.dto.OrderResponse;
import com.neerfin.backend.order.entity.Order;
import com.neerfin.backend.order.entity.OrderItem;
import com.neerfin.backend.order.entity.OrderStatusHistory;
import com.neerfin.backend.order.enums.OrderStatus;
import com.neerfin.backend.order.enums.PaymentMethod;
import com.neerfin.backend.order.enums.PaymentStatus;
import com.neerfin.backend.order.mapper.OrderMapper;
import com.neerfin.backend.order.repository.OrderRepository;
import com.neerfin.backend.product.entity.Product;
import com.neerfin.backend.product.entity.ProductImage;
import com.neerfin.backend.product.enums.SellingType;
import com.neerfin.backend.product.repository.ProductRepository;
import com.neerfin.backend.product.validation.OrderWeightRules;
import com.neerfin.backend.user.entity.User;
import com.neerfin.backend.user.entity.UserRole;
import com.neerfin.backend.user.repository.UserRepository;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class OrderService {

    private final UserRepository users;
    private final CustomerAddressRepository addresses;
    private final CartRepository carts;
    private final CartItemRepository cartItems;
    private final ProductRepository products;
    private final ProductInventoryTransactionRepository inventoryTransactions;
    private final OrderRepository orders;
    private final DeliveryServiceabilityService delivery;

    public OrderService(
            UserRepository users,
            CustomerAddressRepository addresses,
            CartRepository carts,
            CartItemRepository cartItems,
            ProductRepository products,
            ProductInventoryTransactionRepository inventoryTransactions,
            OrderRepository orders,
            DeliveryServiceabilityService delivery
    ) {
        this.users = users;
        this.addresses = addresses;
        this.carts = carts;
        this.cartItems = cartItems;
        this.products = products;
        this.inventoryTransactions = inventoryTransactions;
        this.orders = orders;
        this.delivery = delivery;
    }

    // =========================================================
    // CUSTOMER: PLACE ORDER
    // =========================================================

    @Transactional
    public OrderResponse placeOrder(
            OrderCreateRequest request,
            Authentication authentication
    ) {
        User customer = authenticatedUser(authentication, UserRole.CUSTOMER);

        CustomerAddress address = addresses
                .findByIdAndCustomerId(request.addressId(), customer.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Delivery address not found."
                ));

        // Recheck delivery serviceability before placing the order.
        if (!delivery.checkDelivery(address.getPostalCode()).isServiceable()) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Delivery is not available at the selected address."
            );
        }

        Cart cart = carts.findByCustomerIdForUpdate(customer.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Your cart is empty."
                ));

        List<CartItem> selectedItems = cartItems.findAllForCart(cart.getId());

        if (selectedItems.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Your cart is empty."
            );
        }

        // Lock products in ascending ID order to avoid competing checkout deadlocks.
        Map<Long, Product> lockedProducts = new LinkedHashMap<>();

        selectedItems.stream()
                .map(item -> item.getProduct().getId())
                .distinct()
                .sorted()
                .forEach(productId -> {
                    Product product = products.findWithLockingById(productId)
                            .orElseThrow(() -> conflict(
                                    "A product in your cart is no longer available."
                            ));

                    lockedProducts.put(productId, product);
                });

        Order order = new Order();

        order.setOrderNumber(generateOrderNumber());
        order.setCustomer(customer);

        order.setCustomerName(
                customer.getName() == null || customer.getName().isBlank()
                        ? "Customer"
                        : customer.getName()
        );

        order.setCustomerMobile(customer.getMobileNumber());

        order.setDeliveryAddress(address.getFullAddress());
        order.setDeliveryReceiverName(address.getReceiverName());
        order.setDeliveryReceiverMobile(address.getReceiverMobile());
        order.setCity(address.getCity());
        order.setPostalCode(address.getPostalCode());

        order.setPaymentMethod(PaymentMethod.CASH_ON_DELIVERY);
        order.setPaymentStatus(PaymentStatus.PENDING);

        BigDecimal subtotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        for (CartItem cartItem : selectedItems) {

            Product product = lockedProducts.get(cartItem.getProduct().getId());

            validateProduct(product);

            var option = cartItem.getCuttingOption();

            if (option == null) {
                if (product.getSellingType().requiresCuttingOption()) {
                    throw conflict(
                            "A selected cutting option is required for "
                                    + product.getName() + "."
                    );
                }
            } else if (option.getProduct() == null
                    || !option.getProduct().getId().equals(product.getId())
                    || !Boolean.TRUE.equals(option.getIsActive())
                    || option.getCuttingType() == null
                    || !Boolean.TRUE.equals(option.getCuttingType().getIsActive())) {

                throw conflict(
                        "A selected cutting option is no longer available for "
                                + product.getName() + "."
                );
            }

            long quantity = cartItem.getQuantity() == null
                    ? 0L
                    : cartItem.getQuantity();

            if (quantity <= 0) {
                throw conflict(
                        "Invalid cart quantity for " + product.getName() + "."
                );
            }

            BigDecimal basePrice;
            BigDecimal cuttingPrice = option != null
                    ? option.getAdditionalPrice()
                    : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            BigDecimal lineTotal;
            String quantityUnit;

            if (cuttingPrice == null || cuttingPrice.signum() < 0) {
                throw conflict(
                        "Invalid cutting price configured for "
                                + product.getName() + "."
                );
            }

            // WEIGHT-BASED PRODUCT (BEFORE OR AFTER PROCESSING)
            if (product.getSellingType().isWeightBased()) {

                String weightError = OrderWeightRules.validateCartQuantity(product, quantity);
                if (weightError != null) {
                    throw conflict(weightError);
                }

                basePrice = requiredPrice(
                        product.getPricePerKg(),
                        product.getName()
                );

                long available = product.getStockWeightGrams() == null
                        ? 0L
                        : product.getStockWeightGrams();

                if (available < quantity) {
                    throw conflict(
                            "Insufficient stock for " + product.getName()
                                    + ". Available: " + available + " grams."
                    );
                }

                long remaining = available - quantity;

                product.setStockWeightGrams(remaining);

                if (remaining == 0) {
                    product.setIsAvailable(false);
                }

                quantityUnit = "GRAM";

                lineTotal = basePrice.add(cuttingPrice)
                        .multiply(BigDecimal.valueOf(quantity))
                        .divide(
                                BigDecimal.valueOf(1000),
                                2,
                                RoundingMode.HALF_UP
                        );

                // WHOLE-FISH PRODUCT
            } else if (product.getSellingType() == SellingType.WHOLE_FISH) {

                basePrice = requiredPrice(
                        product.getPricePerFish(),
                        product.getName()
                );

                long available = product.getStockFishCount() == null
                        ? 0L
                        : product.getStockFishCount();

                if (available < quantity) {
                    throw conflict(
                            "Insufficient stock for " + product.getName()
                                    + ". Available: " + available + " fish."
                    );
                }

                long remaining = available - quantity;

                product.setStockFishCount(remaining);

                if (remaining == 0) {
                    product.setIsAvailable(false);
                }

                quantityUnit = "FISH";

                lineTotal = basePrice.add(cuttingPrice)
                        .multiply(BigDecimal.valueOf(quantity));

            } else {
                throw conflict(
                        "Unsupported selling type for " + product.getName() + "."
                );
            }

            BigDecimal effectiveUnitPrice = basePrice.add(cuttingPrice)
                    .setScale(2, RoundingMode.HALF_UP);

            lineTotal = lineTotal.setScale(2, RoundingMode.HALF_UP);

            // Create order item snapshot.
            OrderItem snapshot = new OrderItem();
            ProductImage primaryImage = product.getImages().stream()
                    .filter(image -> Boolean.TRUE.equals(image.getIsPrimary()))
                    .findFirst()
                    .orElseGet(() -> product.getImages().stream().findFirst().orElse(null));

            snapshot.setProductId(product.getId());
            snapshot.setProductName(product.getName());
            snapshot.setProductImageUrl(
                    primaryImage == null ? null : primaryImage.getImageUrl()
            );
            snapshot.setSellingType(product.getSellingType());
            snapshot.setQuantity(quantity);
            snapshot.setQuantityUnit(quantityUnit);
            snapshot.setBaseUnitPrice(basePrice);
            snapshot.setCuttingOptionId(option != null ? option.getId() : null);
            snapshot.setCuttingName(option != null ? option.getCuttingType().getName() : null);
            snapshot.setCuttingPrice(
                    cuttingPrice.setScale(2, RoundingMode.HALF_UP)
            );
            snapshot.setEffectiveUnitPrice(effectiveUnitPrice);
            snapshot.setLineTotal(lineTotal);

            order.addItem(snapshot);

            subtotal = subtotal.add(lineTotal);

            // Record inventory deduction.
            inventoryTransactions.save(
                    new ProductInventoryTransaction(
                            product,
                            InventoryTransactionType.STOCK_OUT,
                            -quantity,
                            "Order " + order.getOrderNumber(),
                            customer
                    )
            );
        }

        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);

        BigDecimal deliveryFee = DeliveryFeePolicy.calculate(subtotal);

        order.setItemsSubtotal(subtotal);
        order.setDeliveryFee(deliveryFee);

        order.setTotalAmount(
                subtotal.add(deliveryFee).setScale(2, RoundingMode.HALF_UP)
        );

        order.addHistory(
                new OrderStatusHistory(
                        OrderStatus.PLACED,
                        customer,
                        "Order placed by customer."
                )
        );

        Order saved = orders.save(order);

        // Clear cart only after successful order creation.
        cartItems.deleteAllByCartId(cart.getId());

        return OrderMapper.toResponse(saved);
    }

    // =========================================================
    // CUSTOMER: ORDER LIST
    // =========================================================

    @Transactional(readOnly = true)
    public OrderPageResponse customerOrders(
            Authentication authentication,
            int page,
            int size
    ) {
        User customer = authenticatedUser(authentication, UserRole.CUSTOMER);

        return OrderMapper.toPage(
                orders.findAllByCustomer_Id(
                        customer.getId(),
                        pageable(page, size)
                )
        );
    }

    // =========================================================
    // CUSTOMER: ORDER DETAILS
    // =========================================================

    @Transactional(readOnly = true)
    public OrderResponse customerOrder(
            Long id,
            Authentication authentication
    ) {
        User customer = authenticatedUser(authentication, UserRole.CUSTOMER);

        Order order = orders.findByIdAndCustomer_Id(id, customer.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found."
                ));

        return OrderMapper.toResponse(order);
    }

    // =========================================================
    // ADMIN: ORDER LIST
    // =========================================================

    @Transactional(readOnly = true)
    public OrderPageResponse adminOrders(
            OrderStatus status,
            String keyword,
            int page,
            int size
    ) {
        String normalized = keyword == null || keyword.isBlank()
                ? null
                : "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";

        return OrderMapper.toPage(
                orders.searchAdminOrders(
                        status,
                        normalized,
                        pageable(page, size)
                )
        );
    }

    // =========================================================
    // ADMIN: ORDER DETAILS
    // =========================================================

    @Transactional(readOnly = true)
    public OrderResponse adminOrder(Long id) {

        Order order = orders.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found."
                ));

        return OrderMapper.toResponse(order);
    }

    // =========================================================
    // CUSTOMER: CANCEL ORDER
    // =========================================================

    @Transactional
    public OrderResponse cancelCustomerOrder(
            Long id,
            Authentication authentication
    ) {
        User customer = authenticatedUser(authentication, UserRole.CUSTOMER);

        Order order = orders.findByIdAndCustomerIdForUpdate(
                        id,
                        customer.getId()
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found."
                ));

        if (order.getStatus() != OrderStatus.PLACED) {
            throw conflict(
                    "Only an order in PLACED status can be cancelled by the customer."
            );
        }

        cancelOrder(
                order,
                customer,
                "Cancelled by customer.",
                true
        );

        return OrderMapper.toResponse(order);
    }

    // =========================================================
    // ADMIN: UPDATE ORDER STATUS
    // =========================================================

    @Transactional
    public OrderResponse updateStatus(
            Long id,
            OrderStatus nextStatus,
            Authentication authentication
    ) {
        User admin = authenticatedUser(authentication, UserRole.ADMIN);

        Order order = orders.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found."
                ));

        if (nextStatus == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Order status is required."
            );
        }

        if (nextStatus == OrderStatus.CANCELLED) {

            OrderStatus currentStatus = order.getStatus();

            boolean restoreStock =
                    currentStatus == OrderStatus.PLACED
                            || currentStatus == OrderStatus.CONFIRMED;

            if (!restoreStock
                    && currentStatus != OrderStatus.PACKED
                    && currentStatus != OrderStatus.OUT_FOR_DELIVERY) {

                throw conflict(
                        "Only orders before delivery can be cancelled by an admin."
                );
            }

            String note = switch (currentStatus) {

                case PLACED, CONFIRMED ->
                        "Cancelled by admin; stock restored.";

                case PACKED ->
                        "Cancelled by admin after packing; stock not restored.";

                case OUT_FOR_DELIVERY ->
                        "Cancelled by admin after dispatch; stock not restored.";

                default ->
                        throw new IllegalStateException(
                                "Unexpected cancellable order status."
                        );
            };

            cancelOrder(order, admin, note, restoreStock);

        } else {

            OrderStatus expected = nextStatusFor(order.getStatus());

            if (nextStatus != expected) {
                throw conflict(
                        "Invalid order status transition from "
                                + order.getStatus()
                                + ". Expected: "
                                + (expected == null
                                ? "no further transition"
                                : expected)
                                + "."
                );
            }

            order.setStatus(nextStatus);
            order.setHandledByAdmin(admin);

            order.addHistory(
                    new OrderStatusHistory(
                            nextStatus,
                            admin,
                            "Status updated by admin."
                    )
            );
        }

        return OrderMapper.toResponse(order);
    }

    // =========================================================
    // ADMIN: COLLECT CASH ON DELIVERY
    // =========================================================

    @Transactional
    public OrderResponse collectCod(
            Long id,
            Authentication authentication
    ) {
        User admin = authenticatedUser(authentication, UserRole.ADMIN);

        Order order = orders.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found."
                ));

        if (order.getPaymentMethod() != PaymentMethod.CASH_ON_DELIVERY) {
            throw conflict("This order is not cash on delivery.");
        }

        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            throw conflict("Payment is already marked as paid.");
        }

        if (order.getStatus() != OrderStatus.OUT_FOR_DELIVERY
                && order.getStatus() != OrderStatus.DELIVERED) {

            throw conflict(
                    "COD can be collected only when the order is out for delivery or delivered."
            );
        }

        order.setPaymentStatus(PaymentStatus.PAID);
        order.setHandledByAdmin(admin);

        return OrderMapper.toResponse(order);
    }

    // =========================================================
    // INTERNAL: CANCEL ORDER AND RESTORE STOCK
    // =========================================================

    private void cancelOrder(
            Order order,
            User actor,
            String note,
            boolean restoreStock
    ) {
        if (restoreStock) {

            // Lock products in ascending ID order.
            List<Long> productIds = order.getItems()
                    .stream()
                    .map(OrderItem::getProductId)
                    .distinct()
                    .sorted()
                    .toList();

            Map<Long, Product> lockedProducts = new LinkedHashMap<>();

            for (Long productId : productIds) {

                Product product = products.findWithLockingById(productId)
                        .orElseThrow(() -> conflict(
                                "Cannot restore stock because a product record is missing."
                        ));

                lockedProducts.put(productId, product);
            }

            for (OrderItem item : order.getItems()) {

                Product product = lockedProducts.get(item.getProductId());

                try {

                    if (item.getSellingType().isWeightBased()) {

                        long current = product.getStockWeightGrams() == null
                                ? 0L
                                : product.getStockWeightGrams();

                        product.setStockWeightGrams(
                                Math.addExact(current, item.getQuantity())
                        );

                    } else {

                        long current = product.getStockFishCount() == null
                                ? 0L
                                : product.getStockFishCount();

                        product.setStockFishCount(
                                Math.addExact(current, item.getQuantity())
                        );
                    }

                } catch (ArithmeticException exception) {

                    throw conflict(
                            "Stock limit exceeded while cancelling order."
                    );
                }

                inventoryTransactions.save(
                        new ProductInventoryTransaction(
                                product,
                                InventoryTransactionType.STOCK_IN,
                                item.getQuantity(),
                                "Stock restored for cancelled order "
                                        + order.getOrderNumber(),
                                actor
                        )
                );
            }
        }

        order.setStatus(OrderStatus.CANCELLED);

        if (actor.getRole() == UserRole.ADMIN) {
            order.setHandledByAdmin(actor);
        }

        order.addHistory(
                new OrderStatusHistory(
                        OrderStatus.CANCELLED,
                        actor,
                        note
                )
        );
    }

    // =========================================================
    // INTERNAL: NEXT ORDER STATUS
    // =========================================================

    private OrderStatus nextStatusFor(OrderStatus current) {

        return switch (current) {

            case PLACED -> OrderStatus.CONFIRMED;

            case CONFIRMED -> OrderStatus.PACKED;

            case PACKED -> OrderStatus.OUT_FOR_DELIVERY;

            case OUT_FOR_DELIVERY -> OrderStatus.DELIVERED;

            default -> null;
        };
    }

    // =========================================================
    // INTERNAL: VALIDATE PRODUCT
    // =========================================================

    private void validateProduct(Product product) {

        if (!Boolean.TRUE.equals(product.getIsActive())
                || !Boolean.TRUE.equals(product.getIsAvailable())) {

            throw conflict(
                    product.getName() + " is currently unavailable."
            );
        }
    }

    // =========================================================
    // INTERNAL: AUTHENTICATE USER
    // =========================================================

    private User authenticatedUser(
            Authentication authentication,
            UserRole expectedRole
    ) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || authentication.getName().isBlank()
                || "anonymousUser".equals(authentication.getName())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required."
            );
        }

        User user = users.findByMobileNumber(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Account not found."
                ));

        if (!user.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Inactive accounts cannot access orders."
            );
        }

        if (user.getRole() != expectedRole) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to access this resource."
            );
        }

        return user;
    }

    // =========================================================
    // INTERNAL: VALIDATE PRICE
    // =========================================================

    private BigDecimal requiredPrice(
            BigDecimal price,
            String productName
    ) {
        if (price == null || price.signum() <= 0) {
            throw conflict(
                    "Invalid price configured for " + productName + "."
            );
        }

        return price.setScale(2, RoundingMode.HALF_UP);
    }

    // =========================================================
    // INTERNAL: PAGINATION
    // =========================================================

    private Pageable pageable(int page, int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be zero or greater and size must be between 1 and 100."
            );
        }

        return PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
                        .and(Sort.by(Sort.Direction.DESC, "id"))
        );
    }

    // =========================================================
    // INTERNAL: GENERATE ORDER NUMBER
    // =========================================================

    private String generateOrderNumber() {

        return "NRF-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 16)
                .toUpperCase(Locale.ROOT);
    }

    // =========================================================
    // INTERNAL: CONFLICT RESPONSE
    // =========================================================

    private ResponseStatusException conflict(String message) {

        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                message
        );
    }
}
