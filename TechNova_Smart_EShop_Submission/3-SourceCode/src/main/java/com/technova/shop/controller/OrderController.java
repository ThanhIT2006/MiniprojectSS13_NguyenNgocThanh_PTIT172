package com.technova.shop.controller;

import com.technova.shop.dto.CreateOrderRequest;
import com.technova.shop.dto.OrderResponse;
import com.technova.shop.service.OrderService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@Valid @RequestBody CreateOrderRequest request, Principal principal) {
        return orderService.create(principal.getName(), request);
    }

    @GetMapping("/me")
    public List<OrderResponse> myOrders(Principal principal) {
        return orderService.getMyOrders(principal.getName());
    }

    @PostMapping("/{id}/pay")
    public OrderResponse pay(@PathVariable Long id, Principal principal) {
        return orderService.pay(principal.getName(), id);
    }
}
