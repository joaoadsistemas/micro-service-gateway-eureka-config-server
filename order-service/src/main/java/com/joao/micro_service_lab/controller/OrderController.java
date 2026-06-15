package com.joao.micro_service_lab.controller;

import com.joao.micro_service_lab.model.Order;
import com.joao.micro_service_lab.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderRepository orderRepository;

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Order> save(@RequestBody Order order) {
        return ResponseEntity.ok(orderRepository.save(order));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("""
    hasRole('ADMIN') 
    or hasAuthority('ORDER_READ')
    """)
    public ResponseEntity<List<Order>> findOrdersByUserId(@PathVariable String userId) {
        return ResponseEntity.ok(orderRepository.findByUserId(userId));
    }
}
