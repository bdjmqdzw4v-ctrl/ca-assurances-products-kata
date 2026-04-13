package com.ca.product.productapp.services.tax;

import com.ca.product.productapp.model.ProductType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ReducedVatTaxStrategy implements TaxStrategy {

    @Override
    public BigDecimal getTvaRate() {
        return new BigDecimal("10");
    }

    @Override
    public boolean supports(ProductType type) {
        return type == ProductType.BOOK;
    }
}
