package com.joao.micro_service_lab.controller;

import com.joao.micro_service_lab.feign.ClientWithOrderResponse;
import com.joao.micro_service_lab.feign.OrderClient;
import com.joao.micro_service_lab.feign.OrderResponse;
import com.joao.micro_service_lab.model.User;
import com.joao.micro_service_lab.repository.UserRepository;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {

    private final UserRepository userRepository;
    private final OrderClient orderClient;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public User save(@RequestBody User user) {
        return userRepository.save(user);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{userId}")
    public ClientWithOrderResponse findUserById(@PathVariable @NotNull String userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        List<OrderResponse> orders = orderClient.findOrdersByUserId(userId);
        return ClientWithOrderResponse.builder()
                .id(userId)
                .name(user.getName())
                .orders(orders).build();
    }
}
