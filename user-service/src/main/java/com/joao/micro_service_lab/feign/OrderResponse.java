package com.joao.micro_service_lab.feign;

import lombok.Builder;

@Builder
public record OrderResponse(String id, String name) {
}
