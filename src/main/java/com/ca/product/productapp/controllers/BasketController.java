package com.ca.product.productapp.controllers;

import com.ca.product.productapp.dtos.BasketRequest;
import com.ca.product.productapp.dtos.InvoiceResponse;
import com.ca.product.productapp.services.BasketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/basket")
@Tag(name = "Panier", description = "Soumission d'un panier et génération de la facture avec taxes")
public class BasketController {

    private final BasketService basketService;

    public BasketController(BasketService basketService) {
        this.basketService = basketService;
    }

    @PostMapping
    @Operation(
        summary = "Calcule la facture d'un panier",
        description = "Reçoit un panier (liste de produits + quantités) et retourne la facture détaillée avec taxes HT/TTC par ligne et en total"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Facture calculée avec succès"),
        @ApiResponse(responseCode = "400", description = "Panier vide"),
        @ApiResponse(responseCode = "404", description = "Produit inconnu dans le panier")
    })
    public InvoiceResponse checkout(@RequestBody BasketRequest basket) {
        return basketService.calculateInvoice(basket);
    }
}
