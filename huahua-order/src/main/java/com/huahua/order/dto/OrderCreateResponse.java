package com.huahua.order.dto;

public record OrderCreateResponse(String messageId, String idempotencyKey, String status) {
}
