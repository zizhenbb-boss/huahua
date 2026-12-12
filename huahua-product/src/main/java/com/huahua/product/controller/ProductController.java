package com.huahua.product.controller;

import com.huahua.api.dto.ProductResponse;
import com.huahua.api.dto.StockDeductRequest;
import com.huahua.api.dto.StockDeductResponse;
import com.huahua.common.core.exception.BusinessException;
import com.huahua.common.core.result.Result;
import com.huahua.product.dto.ProductSaveRequest;
import com.huahua.product.dto.StockView;
import com.huahua.product.service.ProductQueryService;
import com.huahua.product.service.ProductStockService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/product")
public class ProductController {

    private final ProductQueryService productQueryService;
    private final ProductStockService productStockService;

    public ProductController(ProductQueryService productQueryService, ProductStockService productStockService) {
        this.productQueryService = productQueryService;
        this.productStockService = productStockService;
    }

    @GetMapping("/list")
    public Result<List<ProductResponse>> list() {
        return Result.ok(productQueryService.list());
    }

    @GetMapping("/{id}")
    public Result<ProductResponse> detail(@PathVariable Long id) {
        return Result.ok(productQueryService.detail(id));
    }

    @PostMapping
    public Result<ProductResponse> create(@Valid @RequestBody ProductSaveRequest request) {
        return Result.ok(productQueryService.create(request));
    }

    @PostMapping("/stock/preload/{skuId}")
    public Result<StockView> preload(@PathVariable Long skuId) {
        return Result.ok(productStockService.preload(skuId));
    }

    @GetMapping("/stock/{skuId}")
    public Result<StockView> stock(@PathVariable Long skuId) {
        return Result.ok(productStockService.view(skuId));
    }

    @PostMapping("/stock/deduct")
    public Result<StockDeductResponse> deduct(@Valid @RequestBody StockDeductRequest request) {
        return stockResult(() -> productStockService.deduct(request));
    }

    @PostMapping("/stock/restore")
    public Result<StockDeductResponse> restore(@Valid @RequestBody StockDeductRequest request) {
        return stockResult(() -> productStockService.restore(request));
    }

    private Result<StockDeductResponse> stockResult(java.util.function.Supplier<StockDeductResponse> action) {
        try {
            return Result.ok(action.get());
        } catch (BusinessException exception) {
            return Result.fail(exception.getCode(), exception.getMessage());
        }
    }
}
