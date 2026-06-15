package com.example.minimall.mapper;

import com.example.minimall.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface OrderItemMapper {

    int insert(OrderItem orderItem);

    List<OrderItem> selectByOrderId(Long orderId);
}
