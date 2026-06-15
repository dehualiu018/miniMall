package com.example.minimall.service;

import com.example.minimall.common.BizException;
import com.example.minimall.dto.CreateOrderRequest;
import com.example.minimall.dto.OrderResponse;
import com.example.minimall.entity.MallOrder;
import com.example.minimall.entity.OrderItem;
import com.example.minimall.entity.Product;
import com.example.minimall.mapper.OrderItemMapper;
import com.example.minimall.mapper.OrderMapper;
import com.example.minimall.mapper.ProductMapper;
import com.example.minimall.mq.OrderCreatedEvent;
import com.example.minimall.mq.OrderEventProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final ProductMapper productMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductService productService;
    private final RedisLockService redisLockService;
    private final ObjectProvider<OrderEventProducer> orderEventProducerProvider;

    @Transactional(rollbackFor = Exception.class)
    public OrderResponse createOrder(Long userId, CreateOrderRequest request) {
        String lockKey = "lock:order:" + userId + ":" + request.getProductId();
        String lockValue = UUID.randomUUID().toString();
        boolean locked = redisLockService.tryLock(lockKey, lockValue, Duration.ofSeconds(10));
        if (!locked) {
            throw new BizException(429, "下单太频繁，请稍后再试");
        }

        try {
            Product product = productMapper.selectById(request.getProductId());
            if (product == null || product.getStatus() != 1) {
                throw new BizException(404, "商品不存在");
            }

            int updated = productMapper.deductStock(product.getId(), request.getQuantity());
            if (updated == 0) {
                throw new BizException(409, "库存不足");
            }

            BigDecimal totalAmount = product.getPrice().multiply(BigDecimal.valueOf(request.getQuantity()));
            MallOrder order = new MallOrder();
            order.setOrderNo(buildOrderNo(userId));
            order.setUserId(userId);
            order.setTotalAmount(totalAmount);
            order.setStatus(1);
            orderMapper.insert(order);

            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setProductPrice(product.getPrice());
            item.setQuantity(request.getQuantity());
            item.setTotalAmount(totalAmount);
            orderItemMapper.insert(item);

            productService.clearDetailCache(product.getId());
            publishOrderCreated(order);
            return toResponse(order, List.of(item));
        } finally {
            redisLockService.unlock(lockKey, lockValue);
        }
    }

    public OrderResponse getOrder(Long orderId) {
        MallOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException(404, "订单不存在");
        }
        return toResponse(order, orderItemMapper.selectByOrderId(orderId));
    }

    private String buildOrderNo(Long userId) {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return time + userId + UUID.randomUUID().toString().substring(0, 6);
    }

    private void publishOrderCreated(MallOrder order) {
        OrderEventProducer producer = orderEventProducerProvider.getIfAvailable();
        if (producer != null) {
            producer.sendOrderCreated(new OrderCreatedEvent(
                    order.getId(),
                    order.getOrderNo(),
                    order.getUserId(),
                    order.getTotalAmount()
            ));
        }
    }

    private OrderResponse toResponse(MallOrder order, List<OrderItem> items) {
        List<OrderResponse.OrderItemResponse> itemResponses = items.stream()
                .map(item -> new OrderResponse.OrderItemResponse(
                        item.getProductId(),
                        item.getProductName(),
                        item.getProductPrice(),
                        item.getQuantity(),
                        item.getTotalAmount()
                ))
                .toList();
        return new OrderResponse(
                order.getId(),
                order.getOrderNo(),
                order.getTotalAmount(),
                order.getStatus(),
                itemResponses
        );
    }
}
