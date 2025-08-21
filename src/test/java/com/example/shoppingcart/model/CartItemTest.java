package com.example.shoppingcart.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class CartItemTest {

    @Test
    void testCartItemCreation() {
        // Given
        String name = "cornflakes";
        int quantity = 2;
        BigDecimal unitPrice = new BigDecimal("2.52");

        // When
        CartItem item = new CartItem(name, quantity, unitPrice);

        // Then
        assertEquals(name, item.getName());
        assertEquals(quantity, item.getQuantity());
        assertEquals(unitPrice, item.getUnitPrice());
    }

    @Test
    void testTotalPriceCalculation() {
        // Given
        CartItem item = new CartItem("cornflakes", 2, new BigDecimal("2.52"));

        // When
        BigDecimal totalPrice = item.getTotalPrice();

        // Then
        assertEquals(new BigDecimal("5.04"), totalPrice);
    }

    @Test
    void testAddQuantity() {
        // Given
        CartItem item = new CartItem("cornflakes", 1, new BigDecimal("2.52"));

        // When
        item.addQuantity(2);

        // Then
        assertEquals(3, item.getQuantity());
    }

    @Test
    void testSetQuantity() {
        // Given
        CartItem item = new CartItem("cornflakes", 1, new BigDecimal("2.52"));

        // When
        item.setQuantity(5);

        // Then
        assertEquals(5, item.getQuantity());
    }

    @Test
    void testEqualsAndHashCode() {
        // Given
        CartItem item1 = new CartItem("cornflakes", 2, new BigDecimal("2.52"));
        CartItem item2 = new CartItem("cornflakes", 2, new BigDecimal("2.52"));
        CartItem item3 = new CartItem("weetabix", 2, new BigDecimal("2.52"));

        // Then
        assertEquals(item1, item2);
        assertNotEquals(item1, item3);
        assertEquals(item1.hashCode(), item2.hashCode());
        assertNotEquals(item1.hashCode(), item3.hashCode());
    }

    @Test
    void testToString() {
        // Given
        CartItem item = new CartItem("cornflakes", 2, new BigDecimal("2.52"));

        // When
        String toString = item.toString();

        // Then
        assertTrue(toString.contains("cornflakes"));
        assertTrue(toString.contains("2"));
        assertTrue(toString.contains("2.52"));
        assertTrue(toString.contains("5.04"));
    }
}