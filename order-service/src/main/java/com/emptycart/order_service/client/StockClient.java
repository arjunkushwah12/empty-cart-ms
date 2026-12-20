package com.emptycart.order_service.client;

import com.emptycart.order_service.client.RemoteDtos.CartLine;
import com.emptycart.order_service.client.RemoteDtos.ReserveBody;
import com.emptycart.order_service.client.RemoteDtos.StockLine;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class StockClient {

    private static final String BASE = "http://product-service/internal/v1/stock";

    private final RestClient client;
    private final RemoteCall remote;

    public StockClient(@Qualifier("loadBalancedRestClient") RestClient client, RemoteCall remote) {
        this.client = client;
        this.remote = remote;
    }

    public void reserve(Long orderId, List<CartLine> lines, String token) {
        ReserveBody body = new ReserveBody(orderId,
                lines.stream().map(l -> new StockLine(l.listingId(), l.quantity())).toList());
        remote.run("Stock service", () -> client.post().uri(BASE + "/reserve")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve().toBodilessEntity());
    }

    public void confirm(Long orderId, String token) {
        post(BASE + "/" + orderId + "/confirm", token);
    }

    public void release(Long orderId, String token) {
        post(BASE + "/" + orderId + "/release", token);
    }

    private void post(String url, String token) {
        remote.run("Stock service", () -> client.post().uri(url)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve().toBodilessEntity());
    }
}