package com.example.bai4.product;

public class NoProductsUpdatedException extends RuntimeException {

    public NoProductsUpdatedException(String message) {
        super(message);
    }
}
