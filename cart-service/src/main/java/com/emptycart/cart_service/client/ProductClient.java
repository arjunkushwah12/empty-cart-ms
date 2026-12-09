package com.emptycart.cart_service.client;

import com.emptycart.cart_service.dto.ListingInfo;
import com.emptycart.platform.commons.exception.ServiceUnavailableException;
import com.emptycart.platform.commons.model.ApiResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ProductClient {

    private final RestClient client;
    public ProductClient(@Qualifier("loadBalancedRestClient") RestClient client){
        this.client = client;
    }

    public Map<Long, ListingInfo> lookup(Collection<Long> ids,String bearerToken){
        if(ids.isEmpty()){
            return Map.of();
        }
        String csv = ids.stream()
                .map(String::valueOf)//                .map(id -> String.valueOf(id))
                .collect(Collectors.joining(","));
        try {
            ApiResponse<List<ListingInfo>> body = client.get()
                    .uri("http://product-service/api/v1/vendor-products/lookup?ids="+csv)
                    .header(HttpHeaders.AUTHORIZATION,"Bearer "+bearerToken)
                    .retrieve()
                    .body(new ParameterizedTypeReference<ApiResponse<List<ListingInfo>>>() {
                    });

            if(body==null||body.data()==null) {
                return Map.of();
            }
            return body.data().stream().collect(Collectors.toMap(ListingInfo::id, Function.identity()));
        }

        catch(IllegalStateException | RestClientException e){
            throw  new ServiceUnavailableException("Product Service Unavailable",e);
        }
    }

}
