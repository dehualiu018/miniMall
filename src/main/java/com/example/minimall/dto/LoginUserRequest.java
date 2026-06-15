package com.example.minimall.dto;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class LoginUserRequest {

    @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确")
    private String phone;
}
