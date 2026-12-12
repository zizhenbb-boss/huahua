package com.huahua.product.cache;

import com.huahua.api.dto.ProductResponse;
import com.huahua.product.entity.ProductEntity;
import lombok.Data;

@Data
public class ProductCacheValue {

    private Long id;
    private String name;
    private Long price;
    private Integer stock;
    private Integer status;

    public static ProductCacheValue from(ProductEntity entity) {
        ProductCacheValue value = new ProductCacheValue();
        value.setId(entity.getId());
        value.setName(entity.getName());
        value.setPrice(entity.getPrice());
        value.setStock(entity.getStock());
        value.setStatus(entity.getStatus());
        return value;
    }

    public ProductResponse toResponse() {
        return new ProductResponse(id, name, price, stock, status);
    }

    public boolean empty() {
        return id == null;
    }
}
