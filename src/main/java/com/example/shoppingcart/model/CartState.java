package com.example.shoppingcart.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Represents the current state of the shopping cart with calculated totals
 */
public class CartState {
    private final BigDecimal subtotal;
    private final BigDecimal tax;
    private final BigDecimal total;

    public CartState(BigDecimal subtotal, BigDecimal tax, BigDecimal total) {
        this.subtotal = subtotal;
        this.tax = tax;
        this.total = total;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getTax() {
        return tax;
    }

    public BigDecimal getTotal() {
        return total;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CartState cartState = (CartState) o;
        return Objects.equals(subtotal, cartState.subtotal) &&
                Objects.equals(tax, cartState.tax) &&
                Objects.equals(total, cartState.total);
    }

    @Override
    public int hashCode() {
        return Objects.hash(subtotal, tax, total);
    }

    @Override
    public String toString() {
        return String.format("CartState{subtotal=%s, tax=%s, total=%s}", subtotal, tax, total);
    }
}