package com.neerfin.backend.customer.cart.mapper;

import com.neerfin.backend.cutting.entity.CuttingType;
import com.neerfin.backend.cutting.entity.ProductCuttingOption;
import com.neerfin.backend.customer.cart.dto.CartItemResponse;
import com.neerfin.backend.customer.cart.dto.CartResponse;
import com.neerfin.backend.customer.cart.entity.Cart;
import com.neerfin.backend.customer.cart.entity.CartItem;
import com.neerfin.backend.product.entity.Product;
import com.neerfin.backend.product.enums.SellingType;
import com.neerfin.backend.user.entity.User;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CartMapperTest {

    @Test
    void mapsFishBaseCuttingAndCombinedSubtotals() {
        CartItemResponse response = mapItem(
                SellingType.WHOLE_FISH,
                "600.00",
                "20.00",
                2
        );

        assertEquals(new BigDecimal("1200.00"), response.baseSubtotal());
        assertEquals(new BigDecimal("40.00"), response.cuttingSubtotal());
        assertEquals(new BigDecimal("1240.00"), response.subtotal());
    }

    @Test
    void mapsWeightBaseAndCuttingSubtotalsUsingGramQuantity() {
        CartItemResponse response = mapItem(
                SellingType.WEIGHT,
                "1000.00",
                "200.00",
                250
        );

        assertEquals(new BigDecimal("250.00"), response.baseSubtotal());
        assertEquals(new BigDecimal("50.00"), response.cuttingSubtotal());
        assertEquals(new BigDecimal("300.00"), response.subtotal());
    }

    @Test
    void mapsProcessedWeightWithoutCuttingOption() {
        CartItemResponse response = mapItem(
                SellingType.PROCESSED_WEIGHT,
                "1200.00",
                null,
                500
        );

        assertEquals("GRAM", response.quantityUnit());
        assertNull(response.cuttingOptionId());
        assertNull(response.cuttingName());
        assertEquals(new BigDecimal("600.00"), response.baseSubtotal());
        assertEquals(new BigDecimal("0.00"), response.cuttingSubtotal());
        assertEquals(new BigDecimal("600.00"), response.subtotal());
    }

    @Test
    void mapsProcessedWeightWithCuttingOption() {
        CartItemResponse response = mapItem(
                SellingType.PROCESSED_WEIGHT,
                "1000.00",
                "100.00",
                500
        );

        assertEquals("GRAM", response.quantityUnit());
        assertEquals("L cut", response.cuttingName());
        assertEquals(new BigDecimal("500.00"), response.baseSubtotal());
        assertEquals(new BigDecimal("50.00"), response.cuttingSubtotal());
        assertEquals(new BigDecimal("550.00"), response.subtotal());
    }

    @Test
    void mapsOriginalPriceAndDiscountAmountForWeightProduct() {
        Product product = new Product();
        product.setName("Seer Fish");
        product.setSellingType(SellingType.WEIGHT);
        product.setPricePerKg(new BigDecimal("800.00"));
        product.setOriginalPricePerKg(new BigDecimal("1000.00"));
        product.setMinOrderWeightGrams(500L);
        product.setWeightIncrementGrams(250L);

        CartItem item = new CartItem();
        item.setProduct(product);
        item.setQuantity(500L);

        User customer = mock(User.class);
        when(customer.getId()).thenReturn(1L);

        Cart cart = mock(Cart.class);
        when(cart.getCustomer()).thenReturn(customer);

        CartItemResponse response = CartMapper.toResponse(cart, List.of(item)).items().get(0);
        assertEquals(new BigDecimal("1000.00"), response.originalBasePrice());
        assertEquals(new BigDecimal("400.00"), response.baseSubtotal());
        assertEquals(new BigDecimal("100.00"), response.discountAmount());
    }

    private CartItemResponse mapItem(
            SellingType sellingType,
            String basePrice,
            String cuttingPrice,
            long quantity
    ) {
        Product product = new Product();
        product.setName("Fish");
        product.setSellingType(sellingType);
        if (sellingType.isWeightBased()) {
            product.setPricePerKg(new BigDecimal(basePrice));
            product.setMinOrderWeightGrams(250L);
            product.setWeightIncrementGrams(250L);
        } else {
            product.setPricePerFish(new BigDecimal(basePrice));
        }

        ProductCuttingOption cuttingOption = cuttingPrice == null
                ? null
                : new ProductCuttingOption(
                        new CuttingType("L cut"),
                        new BigDecimal(cuttingPrice),
                        0
                );

        CartItem item = new CartItem();
        item.setProduct(product);
        item.setCuttingOption(cuttingOption);
        item.setQuantity(quantity);

        User customer = mock(User.class);
        when(customer.getId()).thenReturn(1L);

        Cart cart = mock(Cart.class);
        when(cart.getCustomer()).thenReturn(customer);

        CartResponse cartResponse = CartMapper.toResponse(cart, List.of(item));
        return cartResponse.items().get(0);
    }
}
