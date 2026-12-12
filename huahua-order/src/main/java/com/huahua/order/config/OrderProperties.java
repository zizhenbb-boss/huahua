package com.huahua.order.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "huahua.order")
public class OrderProperties {

    /**
     * 未支付订单的关单延迟级别。4 约 30 秒，便于联调；16 约 30 分钟。
     */
    private int closeDelayLevel = 4;
}
