package com.example.library.dto;

import com.example.library.entity.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AuthDtos {
    public record LoginRequest(
            @NotBlank(message = "用户名不能为空") String username,
            @NotBlank(message = "密码不能为空") String password,
            @NotBlank(message = "角色不能为空") String role
    ) {}

    public record RegisterRequest(
            @NotBlank(message = "用户名不能为空") String username,
            @NotBlank(message = "密码不能为空") @Size(min = 6, message = "密码至少6位") String password,
            @NotBlank(message = "姓名不能为空") String realName,
            String phone,
            @Email(message = "邮箱格式不正确") String email
    ) {}

    public record AuthResponse(String token, User user) {}

    public record UserCreateRequest(
            @NotBlank(message = "用户名不能为空") String username,
            @NotBlank(message = "密码不能为空") @Size(min = 6, message = "密码至少6位") String password,
            @NotBlank(message = "姓名不能为空") String realName,
            String phone,
            @Email(message = "邮箱格式不正确") String email
    ) {}

    public record UserUpdateRequest(
            @NotBlank(message = "姓名不能为空") String realName,
            String phone,
            @Email(message = "邮箱格式不正确") String email
    ) {}

    public record PasswordRequest(
            @NotBlank(message = "原密码不能为空") String oldPassword,
            @NotBlank(message = "新密码不能为空") @Size(min = 6, message = "新密码至少6位") String newPassword
    ) {}

    public record BookRequest(
            String isbn,
            @NotBlank(message = "书名不能为空") String title,
            @NotBlank(message = "作者不能为空") String author,
            String publisher,
            String category,
            @NotNull(message = "总库存不能为空") @Min(value = 1, message = "总库存至少为1") Integer totalCount,
            String coverUrl,
            String description
    ) {}
}
