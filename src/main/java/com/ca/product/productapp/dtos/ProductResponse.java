package com.ca.product.productapp.dtos;

import com.ca.product.productapp.model.ProductType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Schema(description = "Produit avec son prix TTC calculé")
public class ProductResponse {
    @Schema(description = "Identifiant unique", example = "1")
    Long id;
    @Schema(description = "Libellé du produit", example = "Pain complet")
    String label;
    @Schema(description = "Produit importé ou non", example = "false")
    boolean imported;
    @Schema(description = "Type du produit", example = "FOOD")
    ProductType productType;
    @Schema(description = "Prix hors taxe", example = "2.40")
    BigDecimal priceExcludingTax;
    @Schema(description = "Prix toutes taxes comprises", example = "2.40")
    BigDecimal priceIncludingTax;
}