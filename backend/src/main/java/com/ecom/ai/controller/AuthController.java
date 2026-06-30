package com.ecom.ai.controller;

import com.ecom.ai.common.Result;
import com.ecom.ai.service.AuthService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证接口。
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String username = body.getOrDefault("username", "");
        String password = body.getOrDefault("password", "");
        try {
            return Result.ok(authService.login(username, password));
        } catch (Exception e) {
            return Result.error(401, e.getMessage());
        }
    }
}
