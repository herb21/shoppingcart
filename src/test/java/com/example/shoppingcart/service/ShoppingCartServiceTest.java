package com.example.shoppingcart.service;

import com.example.shoppingcart.exception.PriceApiException;
import com.example.shoppingcart.model.CartItem;
import com.example.shoppingcart.model.CartState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShoppingCartServiceTest {

    @Mock
    private PriceApiClient priceApiClient;

    private ShoppingCartService shoppingCartService;

    @BeforeEach
    void setUp() {
        shoppingCartService = new ShoppingCartService(priceApiClient);
    }

    @Test
    void testAddProductNewItem() throws PriceApiException {
        // Given
        String productName = "cornflakes";
        int quantity = 1;
        BigDecimal price = new BigDecimal("2.52");

        when(priceApiClient.getProductPrice(productName)).thenReturn(price);

        // When
        shoppingCartService.addProduct(productName, quantity);

        // Then
        Map<String, CartItem> items = shoppingCartService.getItems();
        assertEquals(1, items.size());
        assertTrue(items.containsKey(productName));

        CartItem item = items.get(productName);
        assertEquals(productName, item.getName());
        assertEquals(quantity, item.getQuantity());
        assertEquals(price, item.getUnitPrice());
    }

    @Test
    void testAddProductExistingItem() throws PriceApiException {
        // Given
        String productName = "cornflakes";
        BigDecimal price = new BigDecimal("2.52");

        when(priceApiClient.getProductPrice(productName)).thenReturn(price);

        // When
        shoppingCartService.addProduct(productName, 1);
        shoppingCartService.addProduct(productName, 1);

        // Then
        Map<String, CartItem> items = shoppingCartService.getItems();
        assertEquals(1, items.size());
        assertEquals(2, items.get(productName).getQuantity());
    }

    @Test
    void testAddProductInvalidQuantity() {
        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> shoppingCartService.addProduct("cornflakes", 0));

        assertThrows(IllegalArgumentException.class,
                () -> shoppingCartService.addProduct("cornflakes", -1));
    }

    @Test
    void testAddProductNullProductName() {
        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> shoppingCartService.addProduct(null, 1));

        assertThrows(IllegalArgumentException.class,
                () -> shoppingCartService.addProduct("", 1));

        assertThrows(IllegalArgumentException.class,
                () -> shoppingCartService.addProduct("   ", 1));
    }

    @Test
    void testAddProductApiError() throws PriceApiException {
        // Given
        String productName = "invalid_product";
        when(priceApiClient.getProductPrice(productName))
                .thenThrow(new PriceApiException("API Error"));

        // When & Then
        assertThrows(PriceApiException.class,
                () -> shoppingCartService.addProduct(productName, 1));
    }

    @Test
    void testCalculateStateEmptyCart() {
        // When
        CartState state = shoppingCartService.calculateState();

        // Then
        assertEquals(BigDecimal.ZERO.setScale(2), state.getSubtotal());
        assertEquals(BigDecimal.ZERO.setScale(2), state.getTax());
        assertEquals(BigDecimal.ZERO.setScale(2), state.getTotal());
    }

    @Test
    void testCalculateStateSingleItem() throws PriceApiException {
        // Given
        when(priceApiClient.getProductPrice("cornflakes"))
                .thenReturn(new BigDecimal("2.52"));

        shoppingCartService.addProduct("cornflakes", 1);

        // When
        CartState state = shoppingCartService.calculateState();

        // Then
        // Expected: subtotal=2.52, tax=0.315 (rounded up to 0.32), total=2.84
        assertEquals(new BigDecimal("2.52"), state.getSubtotal());
        assertEquals(new BigDecimal("0.32"), state.getTax());
        assertEquals(new BigDecimal("2.84"), state.getTotal());
    }

    @Test
    void testCalculateStateExampleScenario() throws PriceApiException {
        // Given - Mock prices for different products
        when(priceApiClient.getProductPrice("cornflakes"))
                .thenReturn(new BigDecimal("2.52"));
        when(priceApiClient.getProductPrice("weetabix"))
                .thenReturn(new BigDecimal("9.98"));

        // When - Add products as per example
        shoppingCartService.addProduct("cornflakes", 1);  // 1 x cornflakes @ 2.52
        shoppingCartService.addProduct("cornflakes", 1);  // Another 1 x cornflakes @ 2.52
        shoppingCartService.addProduct("weetabix", 1);    // 1 x weetabix @ 9.98

        // Then - Verify cart contents
        Map<String, CartItem> items = shoppingCartService.getItems();
        assertEquals(2, items.get("cornflakes").getQuantity());
        assertEquals(1, items.get("weetabix").getQuantity());

        CartState state = shoppingCartService.calculateState();

        // Expected results from example:
        // Subtotal = 15.02 (2 × 2.52 + 1 × 9.98)
        // Tax = 1.88 (15.02 × 0.125 = 1.8775, rounded up to 1.88)
        // Total = 16.90
        assertEquals(new BigDecimal("15.02"), state.getSubtotal());
        assertEquals(new BigDecimal("1.88"), state.getTax());
        assertEquals(new BigDecimal("16.90"), state.getTotal());
    }

    @Test
    void testCalculateStateRounding() throws PriceApiException {
        // Given
        when(priceApiClient.getProductPrice("test_product"))
                .thenReturn(new BigDecimal("1.234"));

        shoppingCartService.addProduct("test_product", 1);

        // When
        CartState state = shoppingCartService.calculateState();

        // Then
        // 1.234 should round up to 1.24
        // Tax: 1.234 * 0.125 = 0.15425, rounded up to 0.16
        // Total: 1.24 + 0.16 = 1.40
        assertEquals(new BigDecimal("1.24"), state.getSubtotal());
        assertEquals(new BigDecimal("0.16"), state.getTax());
        assertEquals(new BigDecimal("1.40"), state.getTotal());
    }

    @Test
    void testClearCart() throws PriceApiException {
        // Given
        when(priceApiClient.getProductPrice("cornflakes"))
                .thenReturn(new BigDecimal("2.52"));

        shoppingCartService.addProduct("cornflakes", 1);
        assertEquals(1, shoppingCartService.getItemCount());

        // When
        shoppingCartService.clear();

        // Then
        assertTrue(shoppingCartService.isEmpty());
        assertEquals(0, shoppingCartService.getItemCount());
    }

    @Test
    void testGetItemsReturnsCopy() throws PriceApiException {
        // Given
        when(priceApiClient.getProductPrice("cornflakes"))
                .thenReturn(new BigDecimal("2.52"));

        shoppingCartService.addProduct("cornflakes", 1);

        // When
        Map<String, CartItem> items1 = shoppingCartService.getItems();
        Map<String, CartItem> items2 = shoppingCartService.getItems();

        // Then
        assertNotSame(items1, items2); // Different objects
        assertEquals(items1, items2);   // Same content
    }

    @Test
    void testGetTotalQuantity() throws PriceApiException {
        // Given
        when(priceApiClient.getProductPrice(anyString()))
                .thenReturn(new BigDecimal("2.52"));

        // When
        shoppingCartService.addProduct("cornflakes", 2);
        shoppingCartService.addProduct("weetabix", 3);

        // Then
        assertEquals(5, shoppingCartService.getTotalQuantity());
    }

    @Test
    void testIsEmpty() throws PriceApiException {
        // Given
        assertTrue(shoppingCartService.isEmpty());

        when(priceApiClient.getProductPrice("cornflakes"))
                .thenReturn(new BigDecimal("2.52"));

        // When
        shoppingCartService.addProduct("cornflakes", 1);

        // Then
        assertFalse(shoppingCartService.isEmpty());

        // When
        shoppingCartService.clear();

        // Then
        assertTrue(shoppingCartService.isEmpty());
    }
}