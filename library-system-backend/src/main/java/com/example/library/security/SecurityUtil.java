package com.example.library.security;

import com.example.library.entity.User;
import com.example.library.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtil {
    private SecurityUtil() {}

    public static User currentUser(UserRepository userRepository) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("用户不存在"));
    }
}
