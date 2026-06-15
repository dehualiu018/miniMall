package com.example.minimall.mapper;

import com.example.minimall.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper {

    int insert(User user);

    User selectById(Long id);

    User selectByPhone(String phone);
}
