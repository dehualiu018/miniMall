package com.example.minimall.service;

import com.example.minimall.common.BizException;
import com.example.minimall.dto.ProductResponse;
import com.example.minimall.entity.Product;
import com.example.minimall.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private static final String PRODUCT_CACHE_KEY = "product:detail:";

    private final ProductMapper productMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    public List<ProductResponse> listProducts() {
        return productMapper.selectAvailableProducts()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ProductResponse getDetail(Long productId) {
        String key = PRODUCT_CACHE_KEY + productId;
        Object cache = redisTemplate.opsForValue().get(key);
        if (cache instanceof ProductResponse response) {
            return response;
        }

        Product product = productMapper.selectById(productId);
        if (product == null || product.getStatus() != 1) {
            throw new BizException(404, "商品不存在");
        }

        ProductResponse response = toResponse(product);
        redisTemplate.opsForValue().set(key, response, Duration.ofMinutes(10));
        return response;
    }

    public void clearDetailCache(Long productId) {
        redisTemplate.delete(PRODUCT_CACHE_KEY + productId);
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock()
        );
    }
}
