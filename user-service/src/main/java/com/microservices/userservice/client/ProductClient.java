package com.microservices.userservice.client;

import com.microservices.userservice.dto.response.ProductResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Slf4j
@Component
public class ProductClient {

    private final RestTemplate restTemplate;
    private final String productServiceUrl;

    public ProductClient(RestTemplate restTemplate,
                         @Value("${app.product-service-url}") String productServiceUrl) {
        this.restTemplate = restTemplate;
        this.productServiceUrl = productServiceUrl;
    }

    public List<ProductResponse> getProductsById(List<Long> ids) {
        String url = productServiceUrl + "/internal/products/by-ids";
        log.info("CALL product-service POST {} ids={}", url, ids);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        List<ProductResponse> products = restTemplate.exchange(
                url,
                HttpMethod.POST,
                new HttpEntity<>(ids, headers),
                new ParameterizedTypeReference<List<ProductResponse>>() {}
        ).getBody();

        log.info("DONE product-service POST found={}", products != null ? products.size() : 0);
        return products != null ? products : List.of();
    }
}
