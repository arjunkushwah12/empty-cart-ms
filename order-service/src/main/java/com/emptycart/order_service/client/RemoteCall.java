package com.emptycart.order_service.client;

import com.emptycart.order_service.exception.SagaStepException;
import com.emptycart.platform.commons.exception.ServiceUnavailableException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.function.Supplier;

@Component
public class RemoteCall {
    public <T> T run(String service, Supplier<T> call) {
        try {
            return call.get();
        }
        catch (HttpClientErrorException e) { //4xx: the service said no
            throw new SagaStepException(service + "rejected the request ( " + e.getStatusCode().value() + " ) ");
        }
        catch (IllegalStateException | RestClientException e){
            // down, timeout, 5xx
            throw new ServiceUnavailableException(service + " unavailable",e);
        }
    }
}
