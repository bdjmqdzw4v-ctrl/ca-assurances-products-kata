package com.ca.product.productapp.services.tax;

import com.ca.product.productapp.model.ProductType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

// FOOD et MEDICINE : exonérés de TVA
@Component
public class NoVatTaxStrategy implements TaxStrategy {

    @Override
    public BigDecimal getTvaRate() {
        return BigDecimal.ZERO;
    }

    @Override
    public boolean supports(ProductType type) {
        return type == ProductType.FOOD || type == ProductType.MEDICINE;
    }
}
