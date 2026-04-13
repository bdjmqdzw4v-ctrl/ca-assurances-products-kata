package com.ca.product.productapp.services;

import com.ca.product.productapp.model.Product;
import com.ca.product.productapp.services.tax.TaxStrategyResolver;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class TaxService {

    private static final BigDecimal ROUNDING_STEP = new BigDecimal("0.05");
    private static final BigDecimal IMPORT_TAX_RATE = new BigDecimal("5");

    private final TaxStrategyResolver strategyResolver;

    public TaxService(TaxStrategyResolver strategyResolver) {
        this.strategyResolver = strategyResolver;
    }

    public BigDecimal getTvaRate(Product product) {
        return strategyResolver.resolve(product.getProductType()).getTvaRate();
    }

    public BigDecimal getImportTaxRate(Product product) {
        return product.isImported() ? IMPORT_TAX_RATE : BigDecimal.ZERO;
    }

    // arrondi au 5ct supérieur : 1.01 → 1.05, 1.00 → 1.00, 0.99 → 1.00
    public BigDecimal arrondi(BigDecimal value) {
        return value.divide(ROUNDING_STEP, 0, RoundingMode.CEILING)
                .multiply(ROUNDING_STEP);
    }

    public BigDecimal calculatePriceTTC(Product product) {
        BigDecimal pht = product.getPriceExcludingTax();
        BigDecimal tva = getTvaRate(product);
        BigDecimal ti = getImportTaxRate(product);

        BigDecimal taxTva = arrondi(
                pht.multiply(tva).divide(new BigDecimal("100"), 10, RoundingMode.HALF_UP)
        );
        BigDecimal taxImport = arrondi(
                pht.multiply(ti).divide(new BigDecimal("100"), 10, RoundingMode.HALF_UP)
        );

        return pht.add(taxTva).add(taxImport).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateTotalTax(Product product) {
        return calculatePriceTTC(product).subtract(product.getPriceExcludingTax());
    }
}
