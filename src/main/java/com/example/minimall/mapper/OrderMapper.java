package com.example.minimall.mapper;

import com.example.minimall.entity.MallOrder;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper {

    int insert(MallOrder order);

    MallOrder selectById(Long id);
}
