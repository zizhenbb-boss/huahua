package com.huahua.order.dto;

import com.huahua.order.entity.OrderEntity;

import java.time.LocalDateTime;

public record OrderView(
        Long id,
        String orderNo,
        Long userId,
        Long skuId,
        Integer quantity,
        Long amount,
        Long discountAmount,
        Long payAmount,
        String status,
        String idempotencyKey,
        Boolean marketingDegraded,
        LocalDateTime createTime
) {

    public static OrderView queuing(String idempotencyKey) {
        return new OrderView(null, null, null, null, null, null, null, null,
                "QUEUING", idempotencyKey, null, null);
    }

    public static OrderView from(OrderEntity entity) {
        return new OrderView(
                entity.getId(),
                entity.getOrderNo(),
                entity.getUserId(),
                entity.getSkuId(),
                entity.getQuantity(),
                entity.getAmount(),
                entity.getDiscountAmount(),
                entity.getPayAmount(),
                entity.getStatus(),
                entity.getIdempotencyKey(),
                entity.getMarketingDegraded(),
                entity.getCreateTime()
        );
    }
}
