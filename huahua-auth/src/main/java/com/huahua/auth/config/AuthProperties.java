package com.huahua.auth.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "huahua.auth")
public class AuthProperties {

    /**
     * 压测令牌接口开关。正式环境应关闭。
     */
    private boolean stressEnabled = true;

    private String demoPassword = "123456";
}
