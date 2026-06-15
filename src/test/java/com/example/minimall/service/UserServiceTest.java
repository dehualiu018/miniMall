package com.example.minimall.service;

import com.example.minimall.common.BizException;
import com.example.minimall.dto.LoginUserRequest;
import com.example.minimall.dto.UserResponse;
import com.example.minimall.entity.User;
import com.example.minimall.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserService userService;

    @Test
    void loginReturnsUserWhenPhoneExists() {
        User user = new User();
        user.setId(7L);
        user.setUsername("zhangsan");
        user.setPhone("13800000000");
        when(userMapper.selectByPhone("13800000000")).thenReturn(user);

        LoginUserRequest request = new LoginUserRequest();
        request.setPhone("13800000000");

        UserResponse response = userService.login(request);

        assertThat(response.getId()).isEqualTo(7L);
        assertThat(response.getUsername()).isEqualTo("zhangsan");
    }

    @Test
    void loginThrowsWhenPhoneNotFound() {
        when(userMapper.selectByPhone("13900000000")).thenReturn(null);

        LoginUserRequest request = new LoginUserRequest();
        request.setPhone("13900000000");

        assertThatThrownBy(() -> userService.login(request))
                .isInstanceOf(BizException.class)
                .hasMessage("用户不存在，请先注册");
    }
}
