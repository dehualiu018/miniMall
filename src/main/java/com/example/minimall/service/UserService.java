package com.example.minimall.service;

import com.example.minimall.common.BizException;
import com.example.minimall.dto.LoginUserRequest;
import com.example.minimall.dto.RegisterUserRequest;
import com.example.minimall.dto.UserResponse;
import com.example.minimall.entity.User;
import com.example.minimall.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;

    public UserResponse register(RegisterUserRequest request) {
        User oldUser = userMapper.selectByPhone(request.getPhone());
        if (oldUser != null) {
            throw new BizException(409, "手机号已注册");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPhone(request.getPhone());
        userMapper.insert(user);
        return new UserResponse(user.getId(), user.getUsername(), user.getPhone());
    }

    public UserResponse login(LoginUserRequest request) {
        User user = userMapper.selectByPhone(request.getPhone());
        if (user == null) {
            throw new BizException(404, "用户不存在，请先注册");
        }
        return new UserResponse(user.getId(), user.getUsername(), user.getPhone());
    }
}
