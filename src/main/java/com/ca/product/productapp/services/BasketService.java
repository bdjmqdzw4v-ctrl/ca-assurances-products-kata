package com.ca.product.productapp.services;

import com.ca.product.productapp.dtos.BasketItem;
import com.ca.product.productapp.dtos.BasketRequest;
import com.ca.product.productapp.dtos.InvoiceLineItem;
import com.ca.product.productapp.dtos.InvoiceResponse;
import com.ca.product.productapp.exception.EmptyBasketException;
import com.ca.product.productapp.exception.ProductNotFoundException;
import com.ca.product.productapp.gateway.CatalogGateway;
import com.ca.product.productapp.model.Product;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BasketService {

    private final CatalogGateway catalogGateway;
    private final TaxService taxService;

    public BasketService(CatalogGateway catalogGateway, TaxService taxService) {
        this.catalogGateway = catalogGateway;
        this.taxService = taxService;
    }

    public InvoiceResponse calculateInvoice(BasketRequest basket) {
        if (basket.getItems() == null || basket.getItems().isEmpty()) {
            throw new EmptyBasketException();
        }

        // TODO: mettre en cache côté client si le catalogue grossit
        Map<Long, Product> catalog = catalogGateway.findAll().stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        List<InvoiceLineItem> lines = basket.getItems().stream()
                .map(item -> buildLineItem(item, catalog))
                .toList();

        BigDecimal totalHT = lines.stream().map(InvoiceLineItem::getTotalHT).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalTTC = lines.stream().map(InvoiceLineItem::getTotalTTC).reduce(BigDecimal.ZERO, BigDecimal::add);

        return new InvoiceResponse(lines, totalHT, totalTTC, totalTTC.subtract(totalHT));
    }

    private InvoiceLineItem buildLineItem(BasketItem item, Map<Long, Product> catalog) {
        Product product = catalog.get(item.getProductId());
        if (product == null) {
            throw new ProductNotFoundException(item.getProductId());
        }

        BigDecimal qty = BigDecimal.valueOf(item.getQuantity());
        BigDecimal unitHT = product.getPriceExcludingTax();
        BigDecimal unitTTC = taxService.calculatePriceTTC(product);
        BigDecimal lineHT = unitHT.multiply(qty).setScale(2, RoundingMode.HALF_UP);
        BigDecimal lineTTC = unitTTC.multiply(qty).setScale(2, RoundingMode.HALF_UP);

        return new InvoiceLineItem(
                product.getLabel(),
                item.getQuantity(),
                unitHT,
                unitTTC,
                lineHT,
                lineTTC,
                lineTTC.subtract(lineHT)
        );
    }
}
