package com.ca.product.productapp.gateway;

import com.ca.product.productapp.model.Product;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Component
public class RemoteCatalogGateway implements CatalogGateway {

    private final RestTemplate restTemplate;
    private final String catalogUrl;

    public RemoteCatalogGateway(RestTemplate restTemplate,
                                @Value("${catalog.api.url}") String catalogUrl) {
        this.restTemplate = restTemplate;
        this.catalogUrl = catalogUrl;
    }

    @Override
    public List<Product> findAll() {
        Product[] products = restTemplate.getForObject(catalogUrl + "/products", Product[].class);
        return products == null ? List.of() : Arrays.asList(products);
    }
}
