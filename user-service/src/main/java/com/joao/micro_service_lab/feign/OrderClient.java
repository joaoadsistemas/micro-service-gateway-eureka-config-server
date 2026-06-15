package com.joao.micro_service_lab.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "ORDER-SERVICE", configuration = OrderClientConfiguration.class)
public interface OrderClient {

    @GetMapping("orders/user/{userId}")
    List<OrderResponse> findOrdersByUserId(@PathVariable String userId);

}
