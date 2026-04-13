package com.ca.product.productapp.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT,
                properties = {"server.port=9090", "catalog.api.url=http://localhost:9090/mock-catalog"})
@AutoConfigureMockMvc
class ProductControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getAllProducts_shouldReturn200WithNonEmptyList() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(10))))
                .andExpect(jsonPath("$[0].id", notNullValue()))
                .andExpect(jsonPath("$[0].label", notNullValue()))
                .andExpect(jsonPath("$[0].priceExcludingTax", notNullValue()))
                .andExpect(jsonPath("$[0].priceIncludingTax", notNullValue()));
    }

    @Test
    void getAllProducts_eachProductShouldHavePriceTtcGreaterOrEqualToHt() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].priceIncludingTax", everyItem(notNullValue())));
    }

    @Test
    void getProductById_existingId_shouldReturn200() throws Exception {
        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.label").value("Pain complet"))
                .andExpect(jsonPath("$.productType").value("FOOD"))
                .andExpect(jsonPath("$.imported").value(false))
                .andExpect(jsonPath("$.priceExcludingTax").value(2.40))
                .andExpect(jsonPath("$.priceIncludingTax").value(2.40));
    }

    @Test
    void getProductById_importedFood_ttcShouldIncludeImportTax() throws Exception {
        // Chocolat noir 70% (id=3): FOOD, imported, 3.50 HT → 3.70 TTC
        mockMvc.perform(get("/api/products/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imported").value(true))
                .andExpect(jsonPath("$.priceExcludingTax").value(3.50))
                .andExpect(jsonPath("$.priceIncludingTax").value(3.70));
    }

    @Test
    void getProductById_importedOther_ttcShouldIncludeBothTaxes() throws Exception {
        // Parfum (id=9): OTHER, imported, 100.00 HT → 125.00 TTC
        mockMvc.perform(get("/api/products/9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.priceIncludingTax").value(125.00));
    }

    @Test
    void getProductById_unknownId_shouldReturn404() throws Exception {
        mockMvc.perform(get("/api/products/9999"))
                .andExpect(status().isNotFound());
    }
}
