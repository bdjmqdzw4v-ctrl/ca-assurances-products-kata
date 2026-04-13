package com.ca.product.productapp.exception;

public class EmptyBasketException extends RuntimeException {

    public EmptyBasketException() {
        super("Le panier ne peut pas être vide");
    }
}
