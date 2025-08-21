package com.example.shoppingcart.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

/**
 * Response model for Price API
 */
public class ProductPriceResponse {
    @JsonProperty("price")
    private BigDecimal price;

    public ProductPriceResponse() {
    }

    public ProductPriceResponse(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    @Override
    public String toString() {
        return String.format("ProductPriceResponse{price=%s}", price);
    }
}