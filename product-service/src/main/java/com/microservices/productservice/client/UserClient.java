package com.microservices.productservice.client;

import com.microservices.productservice.dto.response.UserSummaryResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Slf4j
@Component
public class UserClient {

    private final RestTemplate restTemplate;
    private final String userServiceUrl;

    public UserClient(RestTemplate restTemplate,
                      @Value("${app.user-service-url}") String userServiceUrl) {
        this.restTemplate = restTemplate;
        this.userServiceUrl = userServiceUrl;
    }

    public void deleteUserProductRelations(Long productId) {
        String url = userServiceUrl + "/internal/users/product/" + productId;
        log.info("CALL user-service DELETE {} productId={}", url, productId);
        restTemplate.delete(url);
        log.info("DONE user-service DELETE productId={}", productId);
    }

    public void updateUserProductRelationName(Long productId, String productName) {
        String url = userServiceUrl + "/internal/users/product/" + productId + "/name?productName=" + productName;
        log.info("CALL user-service PUT {} productId={}", url, productId);
        restTemplate.put(url, null);
        log.info("DONE user-service PUT productId={}", productId);
    }

    public List<UserSummaryResponse> getUsersByProductId(Long productId) {
        String url = userServiceUrl + "/internal/users/product/" + productId;
        log.info("CALL user-service GET {} productId={}", url, productId);

        List<UserSummaryResponse> users = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<UserSummaryResponse>>() {}
        ).getBody();

        log.info("DONE user-service GET productId={} count={}", productId, users != null ? users.size() : 0);
        return users != null ? users : List.of();
    }
}
