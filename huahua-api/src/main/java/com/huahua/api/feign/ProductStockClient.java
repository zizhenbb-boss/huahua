package com.huahua.api.feign;

import com.huahua.api.dto.StockDeductRequest;
import com.huahua.api.dto.StockDeductResponse;
import com.huahua.common.core.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "huahua-product", contextId = "productStockClient", path = "/product/stock")
public interface ProductStockClient {

    @PostMapping("/deduct")
    Result<StockDeductResponse> deduct(@RequestBody StockDeductRequest request);

    @PostMapping("/restore")
    Result<StockDeductResponse> restore(@RequestBody StockDeductRequest request);
}
