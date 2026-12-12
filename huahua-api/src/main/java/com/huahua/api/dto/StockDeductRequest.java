package com.huahua.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record StockDeductRequest(
        @NotNull(message = "商品不能为空") Long skuId,
        @NotNull(message = "数量不能为空") @Min(value = 1, message = "数量至少为 1") Integer quantity,
        String orderNo
) {
}
