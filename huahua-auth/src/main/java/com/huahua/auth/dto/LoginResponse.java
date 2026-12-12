package com.huahua.auth.dto;

public record LoginResponse(String token, Long userId, String username, long expireAt) {
}
