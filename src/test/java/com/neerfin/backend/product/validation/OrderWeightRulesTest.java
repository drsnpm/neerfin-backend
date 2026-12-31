package com.neerfin.backend.product.validation;

import com.neerfin.backend.product.entity.Product;
import com.neerfin.backend.product.enums.SellingType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class OrderWeightRulesTest {

    @Test
    void validatesProductConfigForWeightAndWholeFish() {
        assertNull(OrderWeightRules.validateProductConfig(SellingType.WEIGHT, 500L, 250L));
        assertNull(OrderWeightRules.validateProductConfig(SellingType.PROCESSED_WEIGHT, 400L, 200L));
        assertNull(OrderWeightRules.validateProductConfig(SellingType.WHOLE_FISH, null, null));

        assertNotNull(OrderWeightRules.validateProductConfig(SellingType.WEIGHT, null, 250L));
        assertNotNull(OrderWeightRules.validateProductConfig(SellingType.PROCESSED_WEIGHT, 500L, 0L));
        assertNotNull(OrderWeightRules.validateProductConfig(SellingType.WHOLE_FISH, 500L, 250L));
    }

    @Test
    void validatesCartQuantityAgainstConfiguredMinAndIncrement() {
        Product product = new Product();
        product.setName("Seer Fish");
        product.setSellingType(SellingType.WEIGHT);
        product.setMinOrderWeightGrams(500L);
        product.setWeightIncrementGrams(250L);

        assertNull(OrderWeightRules.validateCartQuantity(product, 500L));
        assertNull(OrderWeightRules.validateCartQuantity(product, 750L));
        assertNull(OrderWeightRules.validateCartQuantity(product, 1000L));

        assertNotNull(OrderWeightRules.validateCartQuantity(product, 250L));
        assertNotNull(OrderWeightRules.validateCartQuantity(product, 600L));
    }

    @Test
    void validatesAdditionalQuantityMatchesIncrement() {
        Product product = new Product();
        product.setName("Cleaned Prawns");
        product.setSellingType(SellingType.PROCESSED_WEIGHT);
        product.setMinOrderWeightGrams(500L);
        product.setWeightIncrementGrams(100L);

        assertNull(OrderWeightRules.validateAdditionalQuantity(product, 100L));
        assertNull(OrderWeightRules.validateAdditionalQuantity(product, 300L));

        assertNotNull(OrderWeightRules.validateAdditionalQuantity(product, 0L));
        assertNotNull(OrderWeightRules.validateAdditionalQuantity(product, 150L));
    }
}
