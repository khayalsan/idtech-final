package dev.khayal.idtech.order.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@FeignClient(name = "couriers", url = "${services.courier.url}", configuration = FeignConfig.class)
public interface CourierClient {
    @RequestMapping(method = RequestMethod.GET, value = "/couriers/available")
    Long getAvailable();
}
