package com.huahua.marketing.fault;

import com.huahua.common.core.exception.BusinessException;
import com.huahua.marketing.config.MarketingProperties;
import org.springframework.stereotype.Component;

@Component
public class FaultInjector {

    private final MarketingProperties properties;

    public FaultInjector(MarketingProperties properties) {
        this.properties = properties;
    }

    public void inject() {
        FaultMode mode = properties.getFaultMode() == null ? FaultMode.NONE : properties.getFaultMode();
        switch (mode) {
            case DELAY -> delay();
            case ERROR -> throw new BusinessException(503, "营销服务故障注入");
            case NONE -> {
            }
        }
    }

    public FaultMode mode() {
        return properties.getFaultMode() == null ? FaultMode.NONE : properties.getFaultMode();
    }

    public long delayMs() {
        return properties.getFaultDelayMs();
    }

    public void update(FaultMode mode, Long delayMs) {
        properties.setFaultMode(mode);
        if (delayMs != null && delayMs > 0) {
            properties.setFaultDelayMs(delayMs);
        }
    }

    private void delay() {
        try {
            Thread.sleep(Math.max(properties.getFaultDelayMs(), 0));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new BusinessException(503, "营销服务故障注入被中断");
        }
    }
}
