package com.ca.product.productapp.services;

import com.ca.product.productapp.dtos.ProductResponse;
import com.ca.product.productapp.exception.ProductNotFoundException;
import com.ca.product.productapp.gateway.CatalogGateway;
import com.ca.product.productapp.mapper.ProductMapper;
import com.ca.product.productapp.model.Product;
import com.ca.product.productapp.model.ProductType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private CatalogGateway catalogGateway;

    @Mock
    private ProductMapper productMapper;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(catalogGateway, productMapper);
    }

    @Test
    void getAllProducts_shouldReturnEnrichedProductsWithTTC() {
        Product p1 = new Product(1L, "Pain", false, ProductType.FOOD, new BigDecimal("1.20"));
        Product p2 = new Product(2L, "Casque", false, ProductType.OTHER, new BigDecimal("49.99"));
        ProductResponse r1 = new ProductResponse(1L, "Pain", false, ProductType.FOOD, new BigDecimal("1.20"), new BigDecimal("1.20"));
        ProductResponse r2 = new ProductResponse(2L, "Casque", false, ProductType.OTHER, new BigDecimal("49.99"), new BigDecimal("59.99"));

        when(catalogGateway.findAll()).thenReturn(List.of(p1, p2));
        when(productMapper.toResponse(p1)).thenReturn(r1);
        when(productMapper.toResponse(p2)).thenReturn(r2);

        List<ProductResponse> result = productService.getAllProducts();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getLabel()).isEqualTo("Pain");
        assertThat(result.get(0).getPriceIncludingTax()).isEqualByComparingTo("1.20");
        assertThat(result.get(1).getPriceIncludingTax()).isEqualByComparingTo("59.99");
    }

    @Test
    void getAllProducts_whenCatalogIsEmpty_shouldReturnEmptyList() {
        when(catalogGateway.findAll()).thenReturn(List.of());

        assertThat(productService.getAllProducts()).isEmpty();
    }

    @Test
    void getProductById_existingId_shouldReturnProduct() {
        Product p = new Product(5L, "Ibuprofène", true, ProductType.MEDICINE, new BigDecimal("3.00"));
        ProductResponse response = new ProductResponse(5L, "Ibuprofène", true, ProductType.MEDICINE, new BigDecimal("3.00"), new BigDecimal("3.15"));

        when(catalogGateway.findAll()).thenReturn(List.of(p));
        when(productMapper.toResponse(p)).thenReturn(response);

        assertThat(productService.getProductById(5L).getPriceIncludingTax()).isEqualByComparingTo("3.15");
    }

    @Test
    void getProductById_unknownId_shouldThrowProductNotFoundException() {
        when(catalogGateway.findAll()).thenReturn(List.of());

        assertThatThrownBy(() -> productService.getProductById(99L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void getAllProducts_shouldPreserveImportedFlag() {
        Product imported = new Product(3L, "Chocolat", true, ProductType.FOOD, new BigDecimal("3.50"));
        ProductResponse response = new ProductResponse(3L, "Chocolat", true, ProductType.FOOD, new BigDecimal("3.50"), new BigDecimal("3.70"));

        when(catalogGateway.findAll()).thenReturn(List.of(imported));
        when(productMapper.toResponse(imported)).thenReturn(response);

        ProductResponse result = productService.getAllProducts().get(0);
        assertThat(result.isImported()).isTrue();
        assertThat(result.getProductType()).isEqualTo(ProductType.FOOD);
    }
}
