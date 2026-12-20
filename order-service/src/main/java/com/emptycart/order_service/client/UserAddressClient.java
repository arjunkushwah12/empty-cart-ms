package com.emptycart.order_service.client;

import com.emptycart.order_service.client.RemoteDtos.UserAddressView;
import com.emptycart.platform.commons.exception.BadRequestException;
import com.emptycart.platform.commons.exception.NotFoundException;
import com.emptycart.platform.commons.model.ApiResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class UserAddressClient {

    private static final String BASE = "http://user-service/api/v1/users/me/addresses";

    private final RestClient client;
    private final RemoteCall remote;

    public UserAddressClient(@Qualifier("loadBalancedRestClient") RestClient client, RemoteCall remote) {
        this.client = client;
        this.remote = remote;
    }

    public UserAddressView get(Long addressId, String token) {
        ApiResponse<UserAddressView>body = remote.run("user-service",()->client.get()
                .uri(BASE + "/" + addressId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer "+token)
                .retrieve()
                .onStatus(status -> status.value()==404,(req,res)-> {
                    throw new NotFoundException("Shipping Address Not Found: "+addressId);
                })
                .onStatus(status -> status.value()== 401 || status.value()==403,(req,res) -> {
                    throw new BadRequestException("Shipping Address Not accessible: "+addressId);
                })
                .body(new ParameterizedTypeReference<ApiResponse<UserAddressView>>() {}));
        if(body == null || body.data() == null) {
            throw new NotFoundException("Shipping Address Not Found: "+addressId);
        }
        return body.data();
    }
}
