package com.ca.product.productapp.services.tax;

import com.ca.product.productapp.model.ProductType;

import java.math.BigDecimal;

public interface TaxStrategy {

    BigDecimal getTvaRate();

    boolean supports(ProductType type);
}
