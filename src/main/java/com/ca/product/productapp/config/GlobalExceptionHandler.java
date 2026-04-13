package com.ca.product.productapp.config;

import com.ca.product.productapp.exception.EmptyBasketException;
import com.ca.product.productapp.exception.ProductNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    record ApiError(String message, LocalDateTime at) {
        static ApiError of(String message) {
            return new ApiError(message, LocalDateTime.now());
        }
    }

    @ExceptionHandler(ProductNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError handleProductNotFound(ProductNotFoundException ex) {
        return ApiError.of(ex.getMessage());
    }

    @ExceptionHandler(EmptyBasketException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleEmptyBasket(EmptyBasketException ex) {
        return ApiError.of(ex.getMessage());
    }
}
