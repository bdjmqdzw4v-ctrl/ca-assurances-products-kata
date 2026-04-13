package com.ca.product.productapp.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT,
                properties = {"server.port=9090", "catalog.api.url=http://localhost:9090/mock-catalog"})
@AutoConfigureMockMvc
class BasketControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void checkout_validBasket_shouldReturnInvoice() throws Exception {
        String body = """
                {
                  "items": [
                    {"productId": 6, "quantity": 1},
                    {"productId": 9, "quantity": 1}
                  ]
                }
                """;

        mockMvc.perform(post("/api/basket")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andExpect(jsonPath("$.totalHT", notNullValue()))
                .andExpect(jsonPath("$.totalTTC", notNullValue()))
                .andExpect(jsonPath("$.totalTaxes", notNullValue()));
    }

    @Test
    void checkout_singleFoodItem_taxShouldBeZero() throws Exception {
        // Pain complet (id=1): FOOD, non-importé, 2.40 HT → aucune taxe
        String body = """
                {"items": [{"productId": 1, "quantity": 2}]}
                """;

        mockMvc.perform(post("/api/basket")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTaxes").value(0.0))
                .andExpect(jsonPath("$.totalHT").value(4.80))
                .andExpect(jsonPath("$.totalTTC").value(4.80));
    }

    @Test
    void checkout_importedOtherProduct_shouldApplyBothTaxes() throws Exception {
        // Parfum (id=9): OTHER, importé, 100.00 HT → TVA 20% + import 5% → 125.00 TTC
        String body = """
                {"items": [{"productId": 9, "quantity": 1}]}
                """;

        mockMvc.perform(post("/api/basket")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalHT").value(100.0))
                .andExpect(jsonPath("$.totalTTC").value(125.00))
                .andExpect(jsonPath("$.totalTaxes").value(25.00));
    }

    @Test
    void checkout_invoiceLineShouldContainProductDetails() throws Exception {
        String body = """
                {"items": [{"productId": 6, "quantity": 2}]}
                """;

        mockMvc.perform(post("/api/basket")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].label").value("Les fourmis"))
                .andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.items[0].unitPriceHT").value(9.00))
                .andExpect(jsonPath("$.items[0].unitPriceTTC").value(9.90))
                .andExpect(jsonPath("$.items[0].totalHT").value(18.00))
                .andExpect(jsonPath("$.items[0].totalTTC").value(19.80));
    }

    @Test
    void checkout_emptyItemsList_shouldReturn400() throws Exception {
        String body = """
                {"items": []}
                """;

        mockMvc.perform(post("/api/basket")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void checkout_unknownProductId_shouldReturn404() throws Exception {
        String body = """
                {"items": [{"productId": 9999, "quantity": 1}]}
                """;

        mockMvc.perform(post("/api/basket")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void checkout_multipleQuantities_totalsShouldBeMultiplied() throws Exception {
        // Doliprane (id=4): MEDICINE, non-importé, 2.50 HT → 2.50 TTC (pas de taxe)
        String body = """
                {"items": [{"productId": 4, "quantity": 3}]}
                """;

        mockMvc.perform(post("/api/basket")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].totalHT").value(7.50))
                .andExpect(jsonPath("$.items[0].totalTTC").value(7.50))
                .andExpect(jsonPath("$.totalTaxes").value(0.0));
    }
}
