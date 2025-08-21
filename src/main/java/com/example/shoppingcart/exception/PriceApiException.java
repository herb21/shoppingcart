package com.example.shoppingcart.exception;

/**
 * Exception thrown when Price API operations fail
 */
public class PriceApiException extends Exception {

    public PriceApiException(String message) {
        super(message);
    }

    public PriceApiException(String message, Throwable cause) {
        super(message, cause);
    }
}