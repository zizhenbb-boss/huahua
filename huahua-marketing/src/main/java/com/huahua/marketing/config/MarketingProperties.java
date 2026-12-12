package com.huahua.marketing.config;

import com.huahua.marketing.fault.FaultMode;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "huahua.marketing")
public class MarketingProperties {

    private FaultMode faultMode = FaultMode.NONE;

    private long faultDelayMs = 3000;
}
