package com.example.minimall.controller;

import com.example.minimall.common.ApiResult;
import com.example.minimall.dto.LoginUserRequest;
import com.example.minimall.dto.RegisterUserRequest;
import com.example.minimall.dto.UserResponse;
import com.example.minimall.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ApiResult<UserResponse> register(@Valid @RequestBody RegisterUserRequest request) {
        return ApiResult.success(userService.register(request));
    }

    @PostMapping("/login")
    public ApiResult<UserResponse> login(@Valid @RequestBody LoginUserRequest request) {
        return ApiResult.success(userService.login(request));
    }
}
