package com.huahua.api.dto;

import jakarta.validation.constraints.NotNull;

public record CouponPreviewRequest(
        @NotNull(message = "用户不能为空") Long userId,
        @NotNull(message = "商品不能为空") Long skuId,
        @NotNull(message = "金额不能为空") Long amount
) {
}
