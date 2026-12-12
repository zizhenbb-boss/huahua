package com.huahua.product.dto;

public record StockView(Long skuId, Integer dbStock, Integer redisStock) {
}
