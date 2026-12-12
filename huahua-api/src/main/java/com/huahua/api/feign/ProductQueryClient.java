package com.huahua.api.feign;

import com.huahua.api.dto.ProductResponse;
import com.huahua.common.core.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "huahua-product", contextId = "productQueryClient", path = "/product")
public interface ProductQueryClient {

    @GetMapping("/{id}")
    Result<ProductResponse> detail(@PathVariable("id") Long id);
}
