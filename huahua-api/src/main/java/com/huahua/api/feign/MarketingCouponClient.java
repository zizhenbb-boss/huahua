package com.huahua.api.feign;

import com.huahua.api.dto.CouponPreviewRequest;
import com.huahua.api.dto.CouponPreviewResponse;
import com.huahua.common.core.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "huahua-marketing", contextId = "marketingCouponClient", path = "/marketing/coupon")
public interface MarketingCouponClient {

    @PostMapping("/preview")
    Result<CouponPreviewResponse> preview(@RequestBody CouponPreviewRequest request);
}
