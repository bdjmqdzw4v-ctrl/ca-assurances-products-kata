package com.ca.product.productapp.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Schema(description = "Ligne de facture pour un produit")
public class InvoiceLineItem {
    @Schema(description = "Libellé du produit", example = "Parfum Chanel No5")
    String label;
    @Schema(description = "Quantité", example = "1")
    int quantity;
    @Schema(description = "Prix unitaire HT", example = "100.00")
    BigDecimal unitPriceHT;
    @Schema(description = "Prix unitaire TTC", example = "125.00")
    BigDecimal unitPriceTTC;
    @Schema(description = "Total HT pour cette ligne", example = "100.00")
    BigDecimal totalHT;
    @Schema(description = "Total TTC pour cette ligne", example = "125.00")
    BigDecimal totalTTC;
    @Schema(description = "Montant total des taxes pour cette ligne", example = "25.00")
    BigDecimal totalTax;
}
