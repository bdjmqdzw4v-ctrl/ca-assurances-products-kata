package com.ca.product.productapp.services.tax;

import com.ca.product.productapp.model.ProductType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class StandardVatTaxStrategy implements TaxStrategy {

    @Override
    public BigDecimal getTvaRate() {
        return new BigDecimal("20");
    }

    @Override
    public boolean supports(ProductType type) {
        return type == ProductType.OTHER;
    }
}
