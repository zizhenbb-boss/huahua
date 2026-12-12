package com.huahua.api.dto;

public record ProductResponse(Long id, String name, Long price, Integer stock, Integer status) {
}
