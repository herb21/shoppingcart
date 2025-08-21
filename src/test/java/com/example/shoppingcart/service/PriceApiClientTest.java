package com.example.shoppingcart.service;

import com.example.shoppingcart.exception.PriceApiException;
import com.example.shoppingcart.model.ProductPriceResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PriceApiClientTest {

    @Mock
    private RestTemplate restTemplate;

    private PriceApiClient priceApiClient;
    private static final String BASE_URL = "https://test-api.com";

    @BeforeEach
    void setUp() {
        priceApiClient = new PriceApiClient(restTemplate, BASE_URL);
    }

    @Test
    void testGetProductPriceSuccess() throws PriceApiException {
        // Given
        String productName = "cornflakes";
        BigDecimal expectedPrice = new BigDecimal("2.52");
        ProductPriceResponse response = new ProductPriceResponse(expectedPrice);
        String expectedUrl = BASE_URL + "/backend-take-home-test-data/cornflakes.json";

        when(restTemplate.getForObject(eq(expectedUrl), eq(ProductPriceResponse.class)))
                .thenReturn(response);

        // When
        BigDecimal actualPrice = priceApiClient.getProductPrice(productName);

        // Then
        assertEquals(expectedPrice, actualPrice);
    }

    @Test
    void testGetProductPriceApiError() {
        // Given
        String productName = "invalid_product";
        String expectedUrl = BASE_URL + "/backend-take-home-test-data/invalid_product.json";

        when(restTemplate.getForObject(eq(expectedUrl), eq(ProductPriceResponse.class)))
                .thenThrow(new RestClientException("API Error"));

        // When & Then
        PriceApiException exception = assertThrows(PriceApiException.class,
                () -> priceApiClient.getProductPrice(productName));

        assertTrue(exception.getMessage().contains("Failed to retrieve price"));
        assertTrue(exception.getMessage().contains(productName));
    }

    @Test
    void testGetProductPriceNullResponse() {
        // Given
        String productName = "cornflakes";
        String expectedUrl = BASE_URL + "/backend-take-home-test-data/cornflakes.json";

        when(restTemplate.getForObject(eq(expectedUrl), eq(ProductPriceResponse.class)))
                .thenReturn(null);

        // When & Then
        PriceApiException exception = assertThrows(PriceApiException.class,
                () -> priceApiClient.getProductPrice(productName));

        assertTrue(exception.getMessage().contains("Price not found"));
        assertTrue(exception.getMessage().contains(productName));
    }

    @Test
    void testGetProductPriceNullPriceInResponse() {
        // Given
        String productName = "cornflakes";
        ProductPriceResponse response = new ProductPriceResponse(null);
        String expectedUrl = BASE_URL + "/backend-take-home-test-data/cornflakes.json";

        when(restTemplate.getForObject(eq(expectedUrl), eq(ProductPriceResponse.class)))
                .thenReturn(response);

        // When & Then
        PriceApiException exception = assertThrows(PriceApiException.class,
                () -> priceApiClient.getProductPrice(productName));

        assertTrue(exception.getMessage().contains("Price not found"));
        assertTrue(exception.getMessage().contains(productName));
    }
}