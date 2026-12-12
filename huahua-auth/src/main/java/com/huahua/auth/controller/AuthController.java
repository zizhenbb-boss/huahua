package com.huahua.auth.controller;

import com.huahua.auth.dto.BatchTokenResponse;
import com.huahua.auth.dto.LoginRequest;
import com.huahua.auth.dto.LoginResponse;
import com.huahua.auth.dto.UserInfoResponse;
import com.huahua.auth.service.AuthService;
import com.huahua.common.core.result.Result;
import com.huahua.common.core.web.LoginUser;
import com.huahua.common.core.web.LoginUserResolver;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    private final AuthService authService;
    private final LoginUserResolver loginUserResolver;

    public AuthController(AuthService authService, LoginUserResolver loginUserResolver) {
        this.authService = authService;
        this.loginUserResolver = loginUserResolver;
    }

    @PostMapping("/auth/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.ok(authService.login(request));
    }

    @PostMapping("/auth/token/batch")
    public Result<BatchTokenResponse> batch(@RequestParam(defaultValue = "100") int count) {
        return Result.ok(authService.batchTokens(count));
    }

    @GetMapping("/auth/me")
    public Result<UserInfoResponse> me(HttpServletRequest request) {
        LoginUser user = loginUserResolver.resolve(request);
        return Result.ok(new UserInfoResponse(user.userId(), user.username()));
    }
}
