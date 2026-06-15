package com.joao.micro_service_lab.feign;

import lombok.Builder;

import java.util.List;

@Builder
public record ClientWithOrderResponse(String id, String name, List<OrderResponse> orders) {
}
