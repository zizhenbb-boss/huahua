package com.huahua.order.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OrderCreateRequest(
        @NotNull(message = "商品不能为空") Long skuId,
        @NotNull(message = "数量不能为空") @Min(value = 1, message = "数量至少为 1") @Max(value = 99, message = "数量过大") Integer quantity,
        @NotBlank(message = "幂等键不能为空") @Size(max = 64, message = "幂等键过长") String idempotencyKey
) {
}
