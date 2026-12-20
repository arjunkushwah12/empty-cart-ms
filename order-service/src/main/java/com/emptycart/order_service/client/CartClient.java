package com.emptycart.order_service.client;

import com.emptycart.order_service.client.RemoteDtos.CartView;
import com.emptycart.platform.commons.model.ApiResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class CartClient {

    private final RestClient client;
    private final RemoteCall remote;

    public CartClient(@Qualifier("loadBalancedRestClient") RestClient client, RemoteCall remote) {
        this.client = client;
        this.remote = remote;
    }

    public CartView get(String token) {
        ApiResponse<CartView> body = remote.run("Cart service", () -> client.get()
                .uri("http://cart-service/api/v1/cart")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .body(new ParameterizedTypeReference<ApiResponse<CartView>>() {}));
        return body.data();
    }

    public void clear(String token) {
        remote.run("Cart service", () -> client.delete()
                .uri("http://cart-service/api/v1/cart")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve().toBodilessEntity());
    }
}