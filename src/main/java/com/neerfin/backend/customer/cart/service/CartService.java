package com.neerfin.backend.customer.cart.service;

import com.neerfin.backend.customer.cart.dto.*;
import com.neerfin.backend.customer.cart.entity.Cart;
import com.neerfin.backend.customer.cart.entity.CartItem;
import com.neerfin.backend.customer.cart.mapper.CartMapper;
import com.neerfin.backend.customer.cart.repository.CartItemRepository;
import com.neerfin.backend.customer.cart.repository.CartRepository;

import com.neerfin.backend.user.entity.User;
import com.neerfin.backend.user.entity.UserRole;
import com.neerfin.backend.user.repository.UserRepository;

import com.neerfin.backend.product.entity.Product;
import com.neerfin.backend.product.enums.SellingType;
import com.neerfin.backend.product.repository.ProductRepository;
import com.neerfin.backend.product.validation.OrderWeightRules;

import com.neerfin.backend.cutting.entity.ProductCuttingOption;
import com.neerfin.backend.cutting.repository.ProductCuttingOptionRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final ProductCuttingOptionRepository cuttingOptionRepository;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            UserRepository userRepository,
            ProductRepository productRepository,
            ProductCuttingOptionRepository cuttingOptionRepository
    ) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.cuttingOptionRepository = cuttingOptionRepository;
    }

    // GET CUSTOMER CART

    @Transactional
    public CartResponse getCart(Authentication authentication) {

        User customer = getCustomer(authentication);

        Cart cart = getOrCreateCart(customer);

        return buildCartResponse(cart);
    }

    // ADD ITEM

    @Transactional
    public CartResponse addItem(
            Authentication authentication,
            CartItemAddRequest request
    ) {

        User customer = getCustomer(authentication);

        Cart cart = getOrCreateCartForUpdate(customer);

        Product product = productRepository
                .findWithLockingById(request.productId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found."
                ));

        validateProduct(product);

        ProductCuttingOption cuttingOption =
                resolveCuttingOption(product, request.cuttingOptionId());

        // Check whether this exact product and cutting option
        // already exist in the cart.

        CartItem existingItem = (cuttingOption != null
                ? cartItemRepository.findMatchingItem(
                        cart.getId(),
                        product.getId(),
                        cuttingOption.getId()
                )
                : cartItemRepository.findMatchingItemWithoutCutting(
                        cart.getId(),
                        product.getId()
                ))
                .orElse(null);

        // Calculate the total quantity of this product
        // across all cutting options.

        long currentProductQuantity = getTotalProductQuantity(
                cart.getId(),
                product.getId()
        );

        long requestedTotal = safeAdd(
                currentProductQuantity,
                request.quantity()
        );

        if (existingItem != null) {
            long updatedQuantity = safeAdd(
                    existingItem.getQuantity(),
                    request.quantity()
            );
            String addError = OrderWeightRules.validateAdditionalQuantity(product, request.quantity());
            if (addError != null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, addError);
            }
            String totalError = OrderWeightRules.validateCartQuantity(product, updatedQuantity);
            if (totalError != null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, totalError);
            }
        } else {
            String qtyError = OrderWeightRules.validateCartQuantity(product, request.quantity());
            if (qtyError != null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, qtyError);
            }
        }

        validateStock(product, requestedTotal);

        if (existingItem != null) {

            long updatedQuantity = safeAdd(
                    existingItem.getQuantity(),
                    request.quantity()
            );

            existingItem.setQuantity(updatedQuantity);

            cartItemRepository.save(existingItem);

        } else {

            CartItem item = new CartItem();

            item.setCart(cart);
            item.setProduct(product);
            item.setCuttingOption(cuttingOption);
            item.setQuantity(request.quantity());

            cartItemRepository.save(item);
        }

        cart.touch();

        return buildCartResponse(cart);
    }

    // UPDATE ITEM

    @Transactional
    public CartResponse updateItem(
            Authentication authentication,
            Long cartItemId,
            CartItemUpdateRequest request
    ) {

        User customer = getCustomer(authentication);

        Cart cart = getOrCreateCartForUpdate(customer);

        CartItem item = cartItemRepository
                .findByIdAndCustomer(cartItemId, customer.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cart item not found."
                ));

        Product product = productRepository
                .findWithLockingById(item.getProduct().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found."
                ));

        validateProduct(product);

        ProductCuttingOption newCuttingOption =
                resolveCuttingOption(product, request.cuttingOptionId());

        // Prevent two rows for the same product and cutting option.

        long duplicateCount = newCuttingOption != null
                ? cartItemRepository.countDuplicateItem(
                        cart.getId(),
                        product.getId(),
                        newCuttingOption.getId(),
                        item.getId()
                )
                : cartItemRepository.countDuplicateItemWithoutCutting(
                        cart.getId(),
                        product.getId(),
                        item.getId()
                );

        if (duplicateCount > 0) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This product with the selected cutting option already exists in your cart."
            );
        }

        // Exclude the current item when calculating total quantity.

        long currentProductQuantity = getTotalProductQuantity(
                cart.getId(),
                product.getId()
        );

        long otherQuantity =
                currentProductQuantity - item.getQuantity();

        long requestedTotal = safeAdd(
                otherQuantity,
                request.quantity()
        );

        String qtyError = OrderWeightRules.validateCartQuantity(product, request.quantity());
        if (qtyError != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, qtyError);
        }

        validateStock(product, requestedTotal);

        item.setQuantity(request.quantity());
        item.setCuttingOption(newCuttingOption);

        cartItemRepository.save(item);

        cart.touch();

        return buildCartResponse(cart);
    }

    // REMOVE ITEM

    @Transactional
    public CartResponse removeItem(
            Authentication authentication,
            Long cartItemId
    ) {

        User customer = getCustomer(authentication);

        Cart cart = getOrCreateCartForUpdate(customer);

        CartItem item = cartItemRepository
                .findByIdAndCustomer(cartItemId, customer.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cart item not found."
                ));

        cartItemRepository.delete(item);

        cart.touch();

        return buildCartResponse(cart);
    }

    // CLEAR CART

    @Transactional
    public CartResponse clearCart(Authentication authentication) {

        User customer = getCustomer(authentication);

        Cart cart = getOrCreateCartForUpdate(customer);

        cartItemRepository.deleteAllByCartId(cart.getId());

        cart.touch();

        return buildCartResponse(cart);
    }

    // CUSTOMER VALIDATION

    private User getCustomer(Authentication authentication) {

        if (authentication == null
                || authentication.getName() == null
                || authentication.getName().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Customer authentication required."
            );
        }

        User customer = userRepository
                .findByMobileNumber(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Customer not found."
                ));

        if (customer.getRole() != UserRole.CUSTOMER) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only customers can access the cart."
            );
        }

        if (!customer.isActive()) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Customer account is inactive."
            );
        }

        return customer;
    }

    // GET OR CREATE CART

    private Cart getOrCreateCart(User customer) {
        Cart existing = cartRepository.findByCustomer_Id(customer.getId()).orElse(null);
        if (existing != null) return existing;

        // Lock the owning user row so two first-time requests cannot create duplicate carts.
        User lockedCustomer = userRepository.findByIdForUpdate(customer.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Customer account not found."));
        return cartRepository.findByCustomer_Id(lockedCustomer.getId()).orElseGet(() -> {
            Cart created = new Cart();
            created.setCustomer(lockedCustomer);
            return cartRepository.saveAndFlush(created);
        });
    }


    // Acquire the same row lock used by order placement before changing cart contents.
    private Cart getOrCreateCartForUpdate(User customer) {
        Cart cart = cartRepository.findByCustomerIdForUpdate(customer.getId()).orElse(null);
        if (cart != null) return cart;

        User lockedCustomer = userRepository.findByIdForUpdate(customer.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Customer account not found."));
        return cartRepository.findByCustomerIdForUpdate(lockedCustomer.getId()).orElseGet(() -> {
            Cart created = new Cart();
            created.setCustomer(lockedCustomer);
            return cartRepository.saveAndFlush(created);
        });
    }

    // PRODUCT VALIDATION

    private void validateProduct(Product product) {

        if (!Boolean.TRUE.equals(product.getIsActive())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This product is inactive."
            );
        }

        if (!Boolean.TRUE.equals(product.getIsAvailable())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This product is currently unavailable."
            );
        }
    }

    // CUTTING OPTION VALIDATION

    private ProductCuttingOption resolveCuttingOption(
            Product product,
            Long cuttingOptionId
    ) {

        if (cuttingOptionId == null) {

            if (product.getSellingType().requiresCuttingOption()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "A valid cutting option is required."
                );
            }

            return null;
        }

        if (cuttingOptionId <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A valid cutting option is required."
            );
        }

        ProductCuttingOption option = cuttingOptionRepository
                .findByIdAndProduct_Id(
                        cuttingOptionId,
                        product.getId()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid cutting option for this product."
                ));

        validateCuttingOption(product, option);

        return option;
    }

    private void validateCuttingOption(
            Product product,
            ProductCuttingOption option
    ) {

        if (!option.getProduct().getId().equals(product.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cutting option does not belong to this product."
            );
        }

        if (!Boolean.TRUE.equals(option.getIsActive())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This cutting option is inactive."
            );
        }

        if (option.getCuttingType() == null
                || !Boolean.TRUE.equals(
                option.getCuttingType().getIsActive()
        )) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This cutting type is inactive."
            );
        }
    }

    // TOTAL PRODUCT QUANTITY IN CART

    private long getTotalProductQuantity(
            Long cartId,
            Long productId
    ) {

        Long quantity = cartItemRepository
                .sumQuantityByCartAndProduct(cartId, productId);

        return quantity == null ? 0L : quantity;
    }

    // STOCK VALIDATION

    private void validateStock(
            Product product,
            long requestedQuantity
    ) {

        if (requestedQuantity <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be greater than zero."
            );
        }

        if (product.getSellingType().isWeightBased()) {

            if (product.getStockWeightGrams() == null
                    || requestedQuantity > product.getStockWeightGrams()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Requested weight exceeds available stock."
                );
            }

        } else if (product.getSellingType() == SellingType.WHOLE_FISH) {

            if (product.getStockFishCount() == null
                    || requestedQuantity > product.getStockFishCount()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Requested fish count exceeds available stock."
                );
            }

        } else {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid product selling type."
            );
        }
    }

    // SAFE QUANTITY ADDITION

    private long safeAdd(long first, long second) {

        try {

            return Math.addExact(first, second);

        } catch (ArithmeticException exception) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Requested quantity is too large."
            );
        }
    }

    // BUILD CART RESPONSE

    private CartResponse buildCartResponse(Cart cart) {

        List<CartItem> items =
                cartItemRepository.findAllForCart(cart.getId());

        return CartMapper.toResponse(cart, items);
    }
}