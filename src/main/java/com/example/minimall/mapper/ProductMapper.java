package com.example.minimall.mapper;

import com.example.minimall.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProductMapper {

    List<Product> selectAvailableProducts();

    Product selectById(Long id);

    int deductStock(@Param("id") Long id, @Param("quantity") Integer quantity);
}
