package com.ca.product.productapp.gateway;

import com.ca.product.productapp.model.Product;

import java.util.List;

public interface CatalogGateway {

    List<Product> findAll();
}
