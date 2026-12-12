package com.huahua.auth.service;

import com.huahua.auth.config.AuthProperties;
import com.huahua.auth.dto.BatchTokenResponse;
import com.huahua.auth.dto.LoginRequest;
import com.huahua.auth.dto.LoginResponse;
import com.huahua.common.core.exception.BusinessException;
import com.huahua.common.core.jwt.JwtProperties;
import com.huahua.common.core.jwt.JwtUtil;
import com.huahua.common.core.web.LoginUser;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class AuthService {

    private static final Pattern STRESS_USER = Pattern.compile("u(\\d+)");

    private final AuthProperties authProperties;
    private final JwtProperties jwtProperties;
    private final JwtUtil jwtUtil;

    public AuthService(AuthProperties authProperties, JwtProperties jwtProperties, JwtUtil jwtUtil) {
        this.authProperties = authProperties;
        this.jwtProperties = jwtProperties;
        this.jwtUtil = jwtUtil;
    }

    public LoginResponse login(LoginRequest request) {
        if (!authProperties.getDemoPassword().equals(request.password())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        LoginUser user = resolve(request.username());
        String token = jwtUtil.create(user.userId(), user.username());
        long expireAt = System.currentTimeMillis() + jwtProperties.getTtl().toMillis();
        return new LoginResponse(token, user.userId(), user.username(), expireAt);
    }

    public BatchTokenResponse batchTokens(int count) {
        if (!authProperties.isStressEnabled()) {
            throw new BusinessException(403, "压测令牌接口未开启");
        }
        if (count < 1 || count > 10000) {
            throw new BusinessException(400, "数量范围是 1 到 10000");
        }
        List<String> tokens = new ArrayList<>(count);
        for (int i = 1; i <= count; i++) {
            tokens.add(jwtUtil.create((long) i, "u" + i, jwtUtil.stressTtl()));
        }
        return new BatchTokenResponse(tokens.size(), tokens);
    }

    private LoginUser resolve(String username) {
        if ("admin".equals(username)) {
            return new LoginUser(1L, "admin");
        }
        Matcher matcher = STRESS_USER.matcher(username);
        if (matcher.matches()) {
            return new LoginUser(Long.valueOf(matcher.group(1)), username);
        }
        throw new BusinessException(401, "用户名或密码错误");
    }
}
