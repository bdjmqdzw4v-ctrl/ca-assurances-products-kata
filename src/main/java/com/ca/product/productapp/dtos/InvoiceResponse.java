package com.ca.product.productapp.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Value;

import java.math.BigDecimal;
import java.util.List;

@Value
@Schema(description = "Facture générée à partir du panier")
public class InvoiceResponse {
    @Schema(description = "Détail par produit")
    List<InvoiceLineItem> items;
    @Schema(description = "Montant total HT du panier", example = "109.00")
    BigDecimal totalHT;
    @Schema(description = "Montant total TTC du panier", example = "134.90")
    BigDecimal totalTTC;
    @Schema(description = "Montant total des taxes", example = "25.90")
    BigDecimal totalTaxes;
}
