package com.example.minimall.controller;

import com.example.minimall.common.ApiResult;
import com.example.minimall.dto.CreateOrderRequest;
import com.example.minimall.dto.OrderResponse;
import com.example.minimall.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ApiResult<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            HttpServletRequest servletRequest
    ) {
        Long userId = (Long) servletRequest.getAttribute("userId");
        return ApiResult.success(orderService.createOrder(userId, request));
    }

    @GetMapping("/{id}")
    public ApiResult<OrderResponse> getOrder(@PathVariable Long id) {
        return ApiResult.success(orderService.getOrder(id));
    }
}
