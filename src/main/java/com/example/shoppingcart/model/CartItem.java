package com.example.shoppingcart.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Represents an item in the shopping cart
 */
public class CartItem {
    private final String name;
    private int quantity;
    private final BigDecimal unitPrice;

    public CartItem(String name, int quantity, BigDecimal unitPrice) {
        this.name = name;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void addQuantity(int additionalQuantity) {
        this.quantity += additionalQuantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    /**
     * Calculate total price for this item (quantity × unit price)
     */
    public BigDecimal getTotalPrice() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CartItem cartItem = (CartItem) o;
        return quantity == cartItem.quantity &&
                Objects.equals(name, cartItem.name) &&
                Objects.equals(unitPrice, cartItem.unitPrice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, quantity, unitPrice);
    }

    @Override
    public String toString() {
        return String.format("CartItem{name='%s', quantity=%d, unitPrice=%s, totalPrice=%s}",
                name, quantity, unitPrice, getTotalPrice());
    }
}