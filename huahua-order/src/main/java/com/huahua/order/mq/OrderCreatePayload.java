package com.huahua.order.mq;

public record OrderCreatePayload(
        Long userId,
        String username,
        Long skuId,
        Integer quantity,
        String idempotencyKey
) {
}
