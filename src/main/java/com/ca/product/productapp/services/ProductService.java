package com.ca.product.productapp.services;

import com.ca.product.productapp.dtos.ProductResponse;
import com.ca.product.productapp.exception.ProductNotFoundException;
import com.ca.product.productapp.gateway.CatalogGateway;
import com.ca.product.productapp.mapper.ProductMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final CatalogGateway catalogGateway;
    private final ProductMapper productMapper;

    public ProductService(CatalogGateway catalogGateway, ProductMapper productMapper) {
        this.catalogGateway = catalogGateway;
        this.productMapper = productMapper;
    }

    public List<ProductResponse> getAllProducts() {
        return catalogGateway.findAll().stream()
                .map(productMapper::toResponse)
                .toList();
    }

    public ProductResponse getProductById(Long id) {
        // on filtre côté appli — catalogue supposé de taille raisonnable
        return catalogGateway.findAll().stream()
                .filter(p -> p.getId().equals(id))
                .map(productMapper::toResponse)
                .findFirst()
                .orElseThrow(() -> new ProductNotFoundException(id));
    }
}
