package com.example.shoppingcart.service;

import com.example.shoppingcart.exception.PriceApiException;
import com.example.shoppingcart.model.CartItem;
import com.example.shoppingcart.model.CartState;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for managing shopping cart operations
 */
@Service
public class ShoppingCartService {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.125"); // 12.5%

    private final PriceApiClient priceApiClient;
    private final Map<String, CartItem> items;

    public ShoppingCartService(PriceApiClient priceApiClient) {
        this.priceApiClient = priceApiClient;
        this.items = new ConcurrentHashMap<>();
    }

    /**
     * Add a product to the cart
     *
     * @param productName Name of the product to add
     * @param quantity    Quantity to add (must be positive)
     * @throws IllegalArgumentException If quantity is not positive
     * @throws PriceApiException       If price retrieval fails
     */
    public void addProduct(String productName, int quantity) throws PriceApiException {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        if (productName == null || productName.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be null or empty");
        }

        // Get price from API
        BigDecimal unitPrice = priceApiClient.getProductPrice(productName);

        // Add to existing item or create new one
        items.compute(productName, (key, existingItem) -> {
            if (existingItem == null) {
                return new CartItem(productName, quantity, unitPrice);
            } else {
                existingItem.addQuantity(quantity);
                return existingItem;
            }
        });
    }

    /**
     * Get all items in the cart
     *
     * @return Copy of all cart items
     */
    public Map<String, CartItem> getItems() {
        return new HashMap<>(items);
    }

    /**
     * Calculate current cart state including subtotal, tax, and total
     *
     * @return CartState with calculated values
     */
    public CartState calculateState() {
        // Calculate subtotal
        BigDecimal subtotal = items.values().stream()
                .map(CartItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calculate tax (12.5% of subtotal)
        BigDecimal tax = subtotal.multiply(TAX_RATE);

        // Calculate total
        BigDecimal total = subtotal.add(tax);

        // Round up to two decimal places using CEILING mode
        subtotal = subtotal.setScale(2, RoundingMode.CEILING);
        tax = tax.setScale(2, RoundingMode.CEILING);
        total = total.setScale(2, RoundingMode.CEILING);

        return new CartState(subtotal, tax, total);
    }

    /**
     * Clear all items from the cart
     */
    public void clear() {
        items.clear();
    }

    /**
     * Get the number of items in the cart
     *
     * @return Number of different products in cart
     */
    public int getItemCount() {
        return items.size();
    }

    /**
     * Get the total quantity of all items in the cart
     *
     * @return Total quantity across all products
     */
    public int getTotalQuantity() {
        return items.values().stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    /**
     * Check if cart is empty
     *
     * @return true if cart has no items
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }
}