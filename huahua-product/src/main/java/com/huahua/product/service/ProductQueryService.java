package com.huahua.product.service;

import com.huahua.api.dto.ProductResponse;
import com.huahua.common.core.exception.BusinessException;
import com.huahua.common.core.id.SnowflakeIdGenerator;
import com.huahua.product.cache.ProductCacheValue;
import com.huahua.product.dto.ProductSaveRequest;
import com.huahua.product.entity.ProductEntity;
import com.huahua.product.mapper.ProductMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProductQueryService {

    private static final String INFO_KEY = "product:info:";

    private final ProductMapper productMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final SnowflakeIdGenerator idGenerator;

    public ProductQueryService(ProductMapper productMapper,
                               RedisTemplate<String, Object> redisTemplate,
                               SnowflakeIdGenerator idGenerator) {
        this.productMapper = productMapper;
        this.redisTemplate = redisTemplate;
        this.idGenerator = idGenerator;
    }

    public ProductResponse detail(Long id) {
        Object cached = redisTemplate.opsForValue().get(INFO_KEY + id);
        if (cached instanceof ProductCacheValue value) {
            if (value.empty()) {
                throw new BusinessException(404, "商品不存在");
            }
            return value.toResponse();
        }
        ProductEntity entity = productMapper.selectById(id);
        if (entity == null) {
            redisTemplate.opsForValue().set(INFO_KEY + id, new ProductCacheValue(), Duration.ofSeconds(30));
            throw new BusinessException(404, "商品不存在");
        }
        ProductCacheValue value = ProductCacheValue.from(entity);
        redisTemplate.opsForValue().set(INFO_KEY + id, value, Duration.ofMinutes(10));
        return value.toResponse();
    }

    public List<ProductResponse> list() {
        return productMapper.selectList(null).stream()
                .map(entity -> ProductCacheValue.from(entity).toResponse())
                .toList();
    }

    public ProductResponse create(ProductSaveRequest request) {
        LocalDateTime now = LocalDateTime.now();
        ProductEntity entity = new ProductEntity();
        entity.setId(idGenerator.nextId());
        entity.setName(request.name());
        entity.setPrice(request.price());
        entity.setStock(request.stock());
        entity.setStatus(1);
        entity.setCreateTime(now);
        entity.setUpdateTime(now);
        productMapper.insert(entity);
        return ProductCacheValue.from(entity).toResponse();
    }

    public void evict(Long id) {
        redisTemplate.delete(INFO_KEY + id);
    }
}
