package com.huahua.marketing.dto;

import com.huahua.marketing.fault.FaultMode;
import jakarta.validation.constraints.NotNull;

public record FaultUpdateRequest(@NotNull(message = "故障模式不能为空") FaultMode mode, Long delayMs) {
}
