package com.ca.product.productapp.controllers;

import com.ca.product.productapp.dtos.ProductResponse;
import com.ca.product.productapp.services.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Produits", description = "Consultation du catalogue produits avec prix TTC calculé")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    @Operation(summary = "Liste tous les produits", description = "Retourne l'intégralité du catalogue avec le prix TTC de chaque produit")
    @ApiResponse(responseCode = "200", description = "Catalogue retourné avec succès")
    public List<ProductResponse> getAllProducts() {
        return productService.getAllProducts();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupère un produit par son identifiant")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Produit trouvé"),
        @ApiResponse(responseCode = "404", description = "Produit introuvable")
    })
    public ProductResponse getById(
            @Parameter(description = "Identifiant du produit", example = "1")
            @PathVariable Long id) {
        return productService.getProductById(id);
    }
}
