package com.ca.product.productapp.services;

import com.ca.product.productapp.dtos.BasketItem;
import com.ca.product.productapp.dtos.BasketRequest;
import com.ca.product.productapp.dtos.InvoiceResponse;
import com.ca.product.productapp.exception.EmptyBasketException;
import com.ca.product.productapp.exception.ProductNotFoundException;
import com.ca.product.productapp.gateway.CatalogGateway;
import com.ca.product.productapp.model.Product;
import com.ca.product.productapp.model.ProductType;
import com.ca.product.productapp.services.tax.NoVatTaxStrategy;
import com.ca.product.productapp.services.tax.ReducedVatTaxStrategy;
import com.ca.product.productapp.services.tax.StandardVatTaxStrategy;
import com.ca.product.productapp.services.tax.TaxStrategyResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BasketServiceTest {

    @Mock
    private CatalogGateway catalogGateway;

    private BasketService basketService;

    // TaxService réel pour vérifier la chaîne de calcul de bout en bout
    private final TaxService taxService = new TaxService(new TaxStrategyResolver(List.of(
            new NoVatTaxStrategy(),
            new ReducedVatTaxStrategy(),
            new StandardVatTaxStrategy()
    )));

    @BeforeEach
    void setUp() {
        basketService = new BasketService(catalogGateway, taxService);
    }

    @Test
    void calculateInvoice_singleItem_shouldComputeCorrectTotals() {
        // Parfum 89.00, OTHER, imported → TTC 111.25 (TVA 20% + import 5%)
        Product parfum = new Product(9L, "Parfum Chanel No5", true, ProductType.OTHER, new BigDecimal("89.00"));
        when(catalogGateway.findAll()).thenReturn(List.of(parfum));

        InvoiceResponse invoice = basketService.calculateInvoice(new BasketRequest(List.of(new BasketItem(9L, 1))));

        assertThat(invoice.getItems()).hasSize(1);
        assertThat(invoice.getTotalHT()).isEqualByComparingTo("89.00");
        assertThat(invoice.getTotalTTC()).isEqualByComparingTo("111.25");
        assertThat(invoice.getTotalTaxes()).isEqualByComparingTo("22.25");
    }

    @Test
    void calculateInvoice_multipleItems_shouldSumTotalsCorrectly() {
        Product livre = new Product(6L, "Le Petit Prince", false, ProductType.BOOK, new BigDecimal("8.90"));
        Product choco = new Product(3L, "Chocolat noir 70%", true, ProductType.FOOD, new BigDecimal("3.50"));
        when(catalogGateway.findAll()).thenReturn(List.of(livre, choco));

        InvoiceResponse invoice = basketService.calculateInvoice(new BasketRequest(List.of(
                new BasketItem(6L, 2),
                new BasketItem(3L, 3)
        )));

        // livre x2: 17.80 HT, 19.60 TTC
        assertThat(invoice.getItems().get(0).getTotalHT()).isEqualByComparingTo("17.80");
        assertThat(invoice.getItems().get(0).getTotalTTC()).isEqualByComparingTo("19.60");
        // choco x3: 10.50 HT, 11.10 TTC
        assertThat(invoice.getItems().get(1).getTotalHT()).isEqualByComparingTo("10.50");
        assertThat(invoice.getItems().get(1).getTotalTTC()).isEqualByComparingTo("11.10");
        assertThat(invoice.getTotalHT()).isEqualByComparingTo("28.30");
        assertThat(invoice.getTotalTTC()).isEqualByComparingTo("30.70");
        assertThat(invoice.getTotalTaxes()).isEqualByComparingTo("2.40");
    }

    @Test
    void calculateInvoice_emptyItemsList_shouldThrowEmptyBasketException() {
        assertThatThrownBy(() -> basketService.calculateInvoice(new BasketRequest(List.of())))
                .isInstanceOf(EmptyBasketException.class);
    }

    @Test
    void calculateInvoice_nullItemsList_shouldThrowEmptyBasketException() {
        assertThatThrownBy(() -> basketService.calculateInvoice(new BasketRequest(null)))
                .isInstanceOf(EmptyBasketException.class);
    }

    @Test
    void calculateInvoice_unknownProductId_shouldThrowProductNotFoundException() {
        when(catalogGateway.findAll()).thenReturn(List.of(
                new Product(1L, "Pain", false, ProductType.FOOD, new BigDecimal("1.20"))
        ));

        assertThatThrownBy(() -> basketService.calculateInvoice(new BasketRequest(List.of(new BasketItem(99L, 1)))))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void calculateInvoice_foodNonImported_shouldHaveZeroTax() {
        when(catalogGateway.findAll()).thenReturn(List.of(
                new Product(1L, "Pain complet", false, ProductType.FOOD, new BigDecimal("1.20"))
        ));

        InvoiceResponse invoice = basketService.calculateInvoice(
                new BasketRequest(List.of(new BasketItem(1L, 1))));

        assertThat(invoice.getTotalTaxes()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(invoice.getTotalTTC()).isEqualByComparingTo("1.20");
    }

    @Test
    void calculateInvoice_lineItemTaxIsCorrect() {
        // Casque 49.99, OTHER → TVA 20% → arrondi(9.998)=10.00 → TTC 59.99; qty=2 → tax=20.00
        when(catalogGateway.findAll()).thenReturn(List.of(
                new Product(8L, "Casque", false, ProductType.OTHER, new BigDecimal("49.99"))
        ));

        InvoiceResponse invoice = basketService.calculateInvoice(
                new BasketRequest(List.of(new BasketItem(8L, 2))));

        assertThat(invoice.getItems().get(0).getTotalTax()).isEqualByComparingTo("20.00");
    }
}
