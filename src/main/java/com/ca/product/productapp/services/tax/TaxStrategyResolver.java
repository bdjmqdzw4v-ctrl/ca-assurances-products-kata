package com.ca.product.productapp.services.tax;

import com.ca.product.productapp.model.ProductType;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TaxStrategyResolver {

    private final List<TaxStrategy> strategies;

    public TaxStrategyResolver(List<TaxStrategy> strategies) {
        this.strategies = strategies;
    }

    public TaxStrategy resolve(ProductType type) {
        return strategies.stream()
                .filter(s -> s.supports(type))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("type non géré : " + type));
    }
}
