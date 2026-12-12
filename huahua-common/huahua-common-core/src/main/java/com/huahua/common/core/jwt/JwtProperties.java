package com.huahua.common.core.jwt;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@Data
@ConfigurationProperties(prefix = "huahua.jwt")
public class JwtProperties {

    /**
     * HS256 密钥，至少 32 字节。网关和认证中心必须一致。
     */
    private String secret = "huahua-demo-jwt-secret-key-32b!";

    private Duration ttl = Duration.ofHours(2);

    private Duration stressTtl = Duration.ofHours(24);
}
