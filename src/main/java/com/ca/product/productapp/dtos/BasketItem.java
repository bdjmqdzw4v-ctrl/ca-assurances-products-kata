package com.ca.product.productapp.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Value;

@Value
@Schema(description = "Ligne du panier")
public class BasketItem {
    @Schema(description = "Identifiant du produit", example = "9")
    Long productId;
    @Schema(description = "Quantité achetée", example = "2")
    int quantity;
}
