package com.emptycart.order_service.client;

import com.emptycart.order_service.client.RemoteDtos.ChargeBody;
import com.emptycart.order_service.client.RemoteDtos.PaymentView;
import com.emptycart.platform.commons.model.ApiResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

@Component
public class PaymentClient {

    private static final String BASE = "http://payment-service/internal/v1/payments";

    private final RestClient client;
    private final RemoteCall remote;

    public PaymentClient(@Qualifier("loadBalancedRestClient") RestClient client, RemoteCall remote) {
        this.client = client;
        this.remote = remote;
    }

    public  PaymentView charge(Long orderId, BigDecimal amount, String token) {
        ApiResponse<PaymentView> body = remote.run("Payment service", () -> client.post().uri(BASE)
                .header(HttpHeaders.AUTHORIZATION,"Bearer "+token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new ChargeBody(orderId, amount))
                .retrieve()
                .body(new ParameterizedTypeReference<ApiResponse<PaymentView>>() {
                })
        );
        return body.data();
    }

    //a 404 means no payment was ever made, so there is nothing to refund.
    public void refund(Long orderId, String token){
        remote.run("Payment service", () -> client.post().uri(BASE+"/"+ orderId+"/refund")
                .header(HttpHeaders.AUTHORIZATION,"Bearer "+token)
                .retrieve()
                .onStatus(status -> status.value() == 404, (request, response) -> { })
                .toBodilessEntity());
    }
}
