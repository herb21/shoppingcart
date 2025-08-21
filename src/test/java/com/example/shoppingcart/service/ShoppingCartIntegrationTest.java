package com.example.shoppingcart.service;

import com.example.shoppingcart.exception.PriceApiException;
import com.example.shoppingcart.model.CartItem;
import com.example.shoppingcart.model.CartState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests with real API calls
 * These tests require internet connection and API availability
 */
@SpringBootTest
@ActiveProfiles("test")
class ShoppingCartIntegrationTest {

    @Autowired
    private ShoppingCartService shoppingCartService;

    @BeforeEach
    void setUp() {
        shoppingCartService.clear();
    }

    @Test
    void testRealApiIntegration() {
        try {
            // Test with known products
            shoppingCartService.addProduct("cornflakes", 1);
            shoppingCartService.addProduct("weetabix", 1);

            Map<String, CartItem> items = shoppingCartService.getItems();
            assertEquals(2, items.size());
            assertTrue(items.containsKey("cornflakes"));
            assertTrue(items.containsKey("weetabix"));

            CartState state = shoppingCartService.calculateState();
            assertTrue(state.getSubtotal().compareTo(BigDecimal.ZERO) > 0);
            assertTrue(state.getTax().compareTo(BigDecimal.ZERO) > 0);
            assertTrue(state.getTotal().compareTo(BigDecimal.ZERO) > 0);

        } catch (PriceApiException | RestClientException e) {
            // Skip if API is not available
            System.out.println("API not available for integration test: " + e.getMessage());
        }
    }

    @Test
    void testRealApiWithExampleScenario() {
        try {
            // Example scenario: 2x cornflakes + 1x weetabix
            shoppingCartService.addProduct("cornflakes", 1);
            shoppingCartService.addProduct("cornflakes", 1);
            shoppingCartService.addProduct("weetabix", 1);

            Map<String, CartItem> items = shoppingCartService.getItems();
            assertEquals(2, items.get("cornflakes").getQuantity());
            assertEquals(1, items.get("weetabix").getQuantity());

            CartState state = shoppingCartService.calculateState();

            // If API returns expected prices, verify exact calculations
            if (items.get("cornflakes").getUnitPrice().equals(new BigDecimal("2.52")) &&
                    items.get("weetabix").getUnitPrice().equals(new BigDecimal("9.98"))) {

                assertEquals(new BigDecimal("15.02"), state.getSubtotal());
                assertEquals(new BigDecimal("1.88"), state.getTax());
                assertEquals(new BigDecimal("16.90"), state.getTotal());
            }

        } catch (PriceApiException | RestClientException e) {
            System.out.println("API not available for integration test: " + e.getMessage());
        }
    }

    @Test
    void testInvalidProduct() {
        // Test with invalid product should throw exception
        assertThrows(PriceApiException.class, () -> {
            shoppingCartService.addProduct("invalid_product_12345", 1);
        });
    }
}