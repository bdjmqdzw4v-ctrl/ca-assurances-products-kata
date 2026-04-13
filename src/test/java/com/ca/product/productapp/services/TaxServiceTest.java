package com.ca.product.productapp.services;

import com.ca.product.productapp.model.Product;
import com.ca.product.productapp.model.ProductType;
import com.ca.product.productapp.services.tax.NoVatTaxStrategy;
import com.ca.product.productapp.services.tax.ReducedVatTaxStrategy;
import com.ca.product.productapp.services.tax.StandardVatTaxStrategy;
import com.ca.product.productapp.services.tax.TaxStrategyResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TaxServiceTest {

    private TaxService taxService;

    @BeforeEach
    void setUp() {
        TaxStrategyResolver resolver = new TaxStrategyResolver(List.of(
                new NoVatTaxStrategy(),
                new ReducedVatTaxStrategy(),
                new StandardVatTaxStrategy()
        ));
        taxService = new TaxService(resolver);
    }

    // --- TVA rate ---

    @Test
    void getTvaRate_food_shouldBeZero() {
        assertThat(taxService.getTvaRate(product(ProductType.FOOD, false, "5.00")))
                .isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void getTvaRate_medicine_shouldBeZero() {
        assertThat(taxService.getTvaRate(product(ProductType.MEDICINE, false, "5.00")))
                .isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void getTvaRate_book_shouldBe10Percent() {
        assertThat(taxService.getTvaRate(product(ProductType.BOOK, false, "5.00")))
                .isEqualByComparingTo(new BigDecimal("10"));
    }

    @Test
    void getTvaRate_other_shouldBe20Percent() {
        assertThat(taxService.getTvaRate(product(ProductType.OTHER, false, "5.00")))
                .isEqualByComparingTo(new BigDecimal("20"));
    }

    // --- Import tax rate ---

    @Test
    void getImportTaxRate_importedProduct_shouldBe5Percent() {
        assertThat(taxService.getImportTaxRate(product(ProductType.FOOD, true, "5.00")))
                .isEqualByComparingTo(new BigDecimal("5"));
    }

    @Test
    void getImportTaxRate_domesticProduct_shouldBeZero() {
        assertThat(taxService.getImportTaxRate(product(ProductType.OTHER, false, "5.00")))
                .isEqualByComparingTo(BigDecimal.ZERO);
    }

    // --- Rounding (table from the spec) ---

    @ParameterizedTest
    @CsvSource({
        "0.95, 0.95",
        "0.99, 1.00",
        "1.00, 1.00",
        "1.01, 1.05",
        "1.02, 1.05"
    })
    void arrondi_shouldRoundUpToNearest5Cents(String input, String expected) {
        assertThat(taxService.arrondi(new BigDecimal(input)))
                .isEqualByComparingTo(new BigDecimal(expected));
    }

    @Test
    void arrondi_zero_shouldReturnZero() {
        assertThat(taxService.arrondi(BigDecimal.ZERO)).isEqualByComparingTo(BigDecimal.ZERO);
    }

    // --- TTC price calculation ---

    @Test
    void calculatePriceTTC_foodNonImported_noTax() {
        assertThat(taxService.calculatePriceTTC(product(ProductType.FOOD, false, "1.20")))
                .isEqualByComparingTo("1.20");
    }

    @Test
    void calculatePriceTTC_foodImported_onlyImportTax() {
        // 3.50 HT, import 5% → arrondi(0.175) = 0.20 → 3.70
        assertThat(taxService.calculatePriceTTC(product(ProductType.FOOD, true, "3.50")))
                .isEqualByComparingTo("3.70");
    }

    @Test
    void calculatePriceTTC_medicineImported_onlyImportTax() {
        // 3.00 HT, import 5% → arrondi(0.15) = 0.15 → 3.15
        assertThat(taxService.calculatePriceTTC(product(ProductType.MEDICINE, true, "3.00")))
                .isEqualByComparingTo("3.15");
    }

    @Test
    void calculatePriceTTC_bookNonImported_reducedTva() {
        // 8.90 HT, TVA 10% → arrondi(0.89) = 0.90 → 9.80
        assertThat(taxService.calculatePriceTTC(product(ProductType.BOOK, false, "8.90")))
                .isEqualByComparingTo("9.80");
    }

    @Test
    void calculatePriceTTC_bookImported_reducedTvaPlusImport() {
        // 12.50 HT, TVA 10% → 1.25, import 5% → arrondi(0.625) = 0.65 → 14.40
        assertThat(taxService.calculatePriceTTC(product(ProductType.BOOK, true, "12.50")))
                .isEqualByComparingTo("14.40");
    }

    @Test
    void calculatePriceTTC_otherNonImported_fullTva() {
        // 49.99 HT, TVA 20% → arrondi(9.998) = 10.00 → 59.99
        assertThat(taxService.calculatePriceTTC(product(ProductType.OTHER, false, "49.99")))
                .isEqualByComparingTo("59.99");
    }

    @Test
    void calculatePriceTTC_otherImported_fullTvaPlusImport() {
        // 89.00 HT, TVA 20% → 17.80, import 5% → 4.45 → 111.25
        assertThat(taxService.calculatePriceTTC(product(ProductType.OTHER, true, "89.00")))
                .isEqualByComparingTo("111.25");
    }

    @Test
    void calculateTotalTax_shouldBeDifferenceBetweenTtcAndHt() {
        assertThat(taxService.calculateTotalTax(product(ProductType.OTHER, false, "49.99")))
                .isEqualByComparingTo("10.00");
    }

    private Product product(ProductType type, boolean imported, String price) {
        return new Product(1L, "Test", imported, type, new BigDecimal(price));
    }
}
