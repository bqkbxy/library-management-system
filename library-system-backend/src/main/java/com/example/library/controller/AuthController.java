package com.example.library.controller;

import com.example.library.common.ApiResponse;
import com.example.library.dto.AuthDtos.*;
import com.example.library.entity.*;
import com.example.library.repository.UserRepository;
import com.example.library.security.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;

    public AuthController(AuthenticationManager authenticationManager, UserRepository users, PasswordEncoder encoder, JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.users = users;
        this.encoder = encoder;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        User user = users.findByUsername(req.username()).orElseThrow(() -> new RuntimeException("用户名或密码错误"));
        if (!user.getRole().name().equalsIgnoreCase(req.role())) {
            throw new RuntimeException("登录角色不匹配，请选择正确身份");
        }
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(req.username(), req.password()));
        return ApiResponse.ok("登录成功", new AuthResponse(jwtUtil.generateToken(user), user));
    }

    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
        if (users.existsByUsername(req.username())) {
            throw new RuntimeException("用户名已存在");
        }
        User user = new User();
        user.setUsername(req.username());
        user.setPassword(encoder.encode(req.password()));
        user.setRealName(req.realName());
        user.setPhone(req.phone());
        user.setEmail(req.email());
        user.setRole(Role.READER);
        users.save(user);
        return ApiResponse.ok("注册成功", new AuthResponse(jwtUtil.generateToken(user), user));
    }
}
