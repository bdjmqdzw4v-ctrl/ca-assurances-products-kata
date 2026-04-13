package com.ca.product.productapp.controllers;

import com.ca.product.productapp.model.Product;
import com.ca.product.productapp.model.ProductType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/mock-catalog")
public class CatalogMockController {

    private static final List<Product> CATALOG = List.of(
        new Product(1L, "Pain complet", false, ProductType.FOOD, new BigDecimal("2.40")),
        new Product(2L, "Skyr", false, ProductType.FOOD, new BigDecimal("2.50")),
        new Product(3L, "Chocolat noir 70%", true, ProductType.FOOD, new BigDecimal("3.50")),
        new Product(4L, "Doliprane 500mg", false, ProductType.MEDICINE, new BigDecimal("2.50")),
        new Product(5L, "Ibuprofène 400mg", true, ProductType.MEDICINE, new BigDecimal("4")),
        new Product(6L, "Les fourmis", false, ProductType.BOOK, new BigDecimal("9.00")),
        new Product(7L, "Harry Potter", true, ProductType.BOOK, new BigDecimal("12.50")),
        new Product(8L, "Casque audio Bluetooth", false, ProductType.OTHER, new BigDecimal("39.99")),
        new Product(9L, "Parfum Chanel No5", true, ProductType.OTHER, new BigDecimal("100.00")),
        new Product(10L, "Montre connectée", true, ProductType.OTHER, new BigDecimal("119.99")),
        new Product(11L, "Cahier A4", false, ProductType.OTHER, new BigDecimal("2.99")),
        new Product(12L, "Aspirine 500mg", false, ProductType.MEDICINE, new BigDecimal("1.80"))
    );

    @GetMapping("/products")
    public List<Product> getAll() {
        return CATALOG;
    }
}
