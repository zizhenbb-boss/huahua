package com.huahua.product.service;

import com.huahua.api.dto.StockDeductRequest;
import com.huahua.api.dto.StockDeductResponse;
import com.huahua.common.core.exception.BusinessException;
import com.huahua.common.redis.lock.DistributedLock;
import com.huahua.common.redis.script.LuaScriptLoader;
import com.huahua.product.dto.StockView;
import com.huahua.product.entity.ProductEntity;
import com.huahua.product.mapper.ProductMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductStockService {

    private final ProductMapper productMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final LuaScriptLoader luaScriptLoader;
    private final ProductQueryService productQueryService;

    public ProductStockService(ProductMapper productMapper,
                               StringRedisTemplate stringRedisTemplate,
                               LuaScriptLoader luaScriptLoader,
                               ProductQueryService productQueryService) {
        this.productMapper = productMapper;
        this.stringRedisTemplate = stringRedisTemplate;
        this.luaScriptLoader = luaScriptLoader;
        this.productQueryService = productQueryService;
    }

    public StockView preload(Long skuId) {
        ProductEntity product = requireProduct(skuId);
        stringRedisTemplate.opsForValue().set(stockKey(skuId), String.valueOf(product.getStock()));
        return view(product);
    }

    public StockView view(Long skuId) {
        return view(requireProduct(skuId));
    }

    @DistributedLock(key = "'product:stock:' + #request.skuId()", leaseSeconds = 15)
    public StockDeductResponse deduct(StockDeductRequest request) {
        ProductEntity product = requireProduct(request.skuId());
        if (product.getStatus() == null || product.getStatus() != 1) {
            throw new BusinessException(409, "商品已下架");
        }
        Long remain = luaScriptLoader.executeLong("stock_deduct", List.of(stockKey(request.skuId())),
                String.valueOf(request.quantity()));
        assertStockResult(remain, false);
        int rows = productMapper.deductStock(request.skuId(), request.quantity());
        if (rows == 0) {
            luaScriptLoader.executeLong("stock_restore", List.of(stockKey(request.skuId())),
                    String.valueOf(request.quantity()));
            throw new BusinessException(409, "库存不足");
        }
        productQueryService.evict(request.skuId());
        return new StockDeductResponse(request.skuId(), remain.intValue());
    }

    @DistributedLock(key = "'product:stock:' + #request.skuId()", leaseSeconds = 15)
    public StockDeductResponse restore(StockDeductRequest request) {
        requireProduct(request.skuId());
        Long remain = luaScriptLoader.executeLong("stock_restore", List.of(stockKey(request.skuId())),
                String.valueOf(request.quantity()));
        assertStockResult(remain, true);
        int rows = productMapper.restoreStock(request.skuId(), request.quantity());
        if (rows == 0) {
            throw new BusinessException(404, "商品不存在");
        }
        productQueryService.evict(request.skuId());
        return new StockDeductResponse(request.skuId(), remain.intValue());
    }

    private void assertStockResult(Long remain, boolean restore) {
        if (remain == null || remain == -2) {
            throw new BusinessException(400, "库存未预热");
        }
        if (!restore && remain == -1) {
            throw new BusinessException(409, "库存不足");
        }
    }

    private ProductEntity requireProduct(Long skuId) {
        ProductEntity product = productMapper.selectById(skuId);
        if (product == null) {
            throw new BusinessException(404, "商品不存在");
        }
        return product;
    }

    private StockView view(ProductEntity product) {
        String redisStock = stringRedisTemplate.opsForValue().get(stockKey(product.getId()));
        Integer cached = redisStock == null ? null : Integer.valueOf(redisStock);
        return new StockView(product.getId(), product.getStock(), cached);
    }

    private String stockKey(Long skuId) {
        return "product:stock:" + skuId;
    }
}
