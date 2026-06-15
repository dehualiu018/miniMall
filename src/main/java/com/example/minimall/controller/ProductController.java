package com.example.minimall.controller;

import com.example.minimall.common.ApiResult;
import com.example.minimall.dto.ProductResponse;
import com.example.minimall.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ApiResult<List<ProductResponse>> listProducts() {
        return ApiResult.success(productService.listProducts());
    }

    @GetMapping("/{id}")
    public ApiResult<ProductResponse> getDetail(@PathVariable Long id) {
        return ApiResult.success(productService.getDetail(id));
    }
}
