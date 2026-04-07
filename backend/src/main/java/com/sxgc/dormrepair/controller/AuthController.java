package com.sxgc.dormrepair.controller;

import com.sxgc.dormrepair.common.ApiResponse;
import com.sxgc.dormrepair.dto.LoginRequest;
import com.sxgc.dormrepair.dto.LoginResponse;
import com.sxgc.dormrepair.dto.RegisterRequest;
import com.sxgc.dormrepair.service.AuthService;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/health")
    public ApiResponse<String> health() {
        return ApiResponse.ok("ok");
    }

    @PostMapping("/auth/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    @PostMapping("/auth/register")
    public ApiResponse<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.registerStudent(request.getUsername(), request.getPassword(), request.getPhone());
        return ApiResponse.ok("注册成功", null);
    }
}
