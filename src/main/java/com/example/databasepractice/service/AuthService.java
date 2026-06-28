package com.example.databasepractice.service;

import com.example.databasepractice.domain.UserAccount;
import com.example.databasepractice.domain.UserStatus;
import com.example.databasepractice.dto.LoginRequest;
import com.example.databasepractice.dto.LoginResponse;
import com.example.databasepractice.mapper.UserMapper;
import com.example.databasepractice.util.PasswordUtil;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserMapper userMapper;

    public AuthService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public LoginResponse login(LoginRequest request) {
        UserAccount user = userMapper.findByUsername(request.username());
        if (user == null || user.status() != UserStatus.ACTIVE) {
            throw new IllegalArgumentException("账号不存在或已停用");
        }
        if (!PasswordUtil.matches(request.password(), user.passwordHash())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        return new LoginResponse(user.id(), user.username(), user.displayName(), user.role());
    }
}
