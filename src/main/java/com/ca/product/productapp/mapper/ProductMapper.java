package com.ca.product.productapp.mapper;

import com.ca.product.productapp.dtos.ProductResponse;
import com.ca.product.productapp.model.Product;
import com.ca.product.productapp.services.TaxService;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    private final TaxService taxService;

    public ProductMapper(TaxService taxService) {
        this.taxService = taxService;
    }

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getLabel(),
                product.isImported(),
                product.getProductType(),
                product.getPriceExcludingTax(),
                taxService.calculatePriceTTC(product)
        );
    }
}
