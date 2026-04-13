package com.ca.product.productapp.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Value;

import java.util.List;

@Value
@Schema(description = "Panier d'achat à soumettre pour facturation")
public class BasketRequest {
    @Schema(description = "Liste des produits avec leurs quantités (non vide)", requiredMode = Schema.RequiredMode.REQUIRED)
    List<BasketItem> items;
}
