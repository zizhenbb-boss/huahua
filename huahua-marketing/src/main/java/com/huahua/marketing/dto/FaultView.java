package com.huahua.marketing.dto;

import com.huahua.marketing.fault.FaultMode;

public record FaultView(FaultMode mode, long delayMs) {
}
