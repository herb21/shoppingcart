package com.example.shoppingcart.service;

import com.example.shoppingcart.model.ProductPriceResponse;
import com.example.shoppingcart.exception.PriceApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

/**
 * Client for interacting with the Price API
 */
@Component
public class PriceApiClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public PriceApiClient(RestTemplate restTemplate,
                          @Value("${price.api.base-url:https://equalexperts.github.io}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    /**
     * Retrieve the price for a product from the API
     *
     * @param productName Name of the product
     * @return Price of the product
     * @throws PriceApiException If API request fails or price not found
     */
    public BigDecimal getProductPrice(String productName) throws PriceApiException {
        try {
            String url = baseUrl + "/backend-take-home-test-data/" + productName + ".json";
            ProductPriceResponse response = restTemplate.getForObject(url, ProductPriceResponse.class);

            if (response == null || response.getPrice() == null) {
                throw new PriceApiException("Price not found for product: " + productName);
            }

            return response.getPrice();
        } catch (RestClientException e) {
            throw new PriceApiException("Failed to retrieve price for product: " + productName, e);
        }
    }
}