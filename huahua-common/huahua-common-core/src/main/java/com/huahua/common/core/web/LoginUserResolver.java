package com.huahua.common.core.web;

import com.huahua.common.core.exception.BusinessException;
import com.huahua.common.core.jwt.JwtPayload;
import com.huahua.common.core.jwt.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.util.StringUtils;

/**
 * 优先信任网关写入的用户头；直连服务调试时再解析 Authorization。
 */
public class LoginUserResolver {

    private final JwtUtil jwtUtil;

    public LoginUserResolver(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    public LoginUser resolve(HttpServletRequest request) {
        String userId = request.getHeader("X-User-Id");
        if (StringUtils.hasText(userId)) {
            return new LoginUser(Long.valueOf(userId), request.getHeader("X-Username"));
        }
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(authorization) && authorization.startsWith("Bearer ")) {
            JwtPayload payload = jwtUtil.parse(authorization.substring(7).trim());
            return new LoginUser(payload.userId(), payload.username());
        }
        throw new BusinessException(401, "未登录");
    }
}
