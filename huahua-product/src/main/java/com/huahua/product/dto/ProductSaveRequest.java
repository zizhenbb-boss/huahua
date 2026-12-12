package com.huahua.product.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductSaveRequest(
        @NotBlank(message = "商品名称不能为空") @Size(max = 128, message = "商品名称过长") String name,
        @NotNull(message = "价格不能为空") @Min(value = 0, message = "价格不能为负") Long price,
        @NotNull(message = "库存不能为空") @Min(value = 0, message = "库存不能为负") Integer stock
) {
}
