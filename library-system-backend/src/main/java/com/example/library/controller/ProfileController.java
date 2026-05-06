package com.example.library.controller;

import com.example.library.common.ApiResponse;
import com.example.library.dto.AuthDtos.*;
import com.example.library.entity.User;
import com.example.library.repository.UserRepository;
import com.example.library.security.SecurityUtil;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/me")
public class ProfileController {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public ProfileController(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @GetMapping
    public ApiResponse<User> me() {
        return ApiResponse.ok(SecurityUtil.currentUser(users));
    }

    @PutMapping("/profile")
    public ApiResponse<User> update(@Valid @RequestBody UserUpdateRequest req) {
        User user = SecurityUtil.currentUser(users);
        user.setRealName(req.realName());
        user.setPhone(req.phone());
        user.setEmail(req.email());
        return ApiResponse.ok("个人信息已更新", users.save(user));
    }

    @PutMapping("/password")
    public ApiResponse<Void> password(@Valid @RequestBody PasswordRequest req) {
        User user = SecurityUtil.currentUser(users);
        if (!encoder.matches(req.oldPassword(), user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        user.setPassword(encoder.encode(req.newPassword()));
        users.save(user);
        return ApiResponse.ok("密码已修改，请重新登录", null);
    }
}
