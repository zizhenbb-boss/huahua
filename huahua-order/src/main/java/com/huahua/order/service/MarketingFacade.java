package com.huahua.order.service;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.huahua.api.dto.CouponPreviewRequest;
import com.huahua.api.dto.CouponPreviewResponse;
import com.huahua.api.feign.MarketingCouponClient;
import com.huahua.common.core.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MarketingFacade {

    private final MarketingCouponClient marketingCouponClient;

    public MarketingFacade(MarketingCouponClient marketingCouponClient) {
        this.marketingCouponClient = marketingCouponClient;
    }

    @SentinelResource(value = "marketingCouponPreview", fallback = "fallback", blockHandler = "block")
    public CouponPreviewResponse preview(CouponPreviewRequest request) {
        Result<CouponPreviewResponse> result = marketingCouponClient.preview(request);
        if (result == null || result.getCode() != 200 || result.getData() == null) {
            throw new IllegalStateException(result == null ? "营销服务无响应" : result.getMessage());
        }
        return result.getData();
    }

    public CouponPreviewResponse fallback(CouponPreviewRequest request, Throwable throwable) {
        log.warn("营销服务调用失败，订单继续且不使用优惠 userId={} skuId={} reason={}",
                request.userId(), request.skuId(), throwable.toString());
        return CouponPreviewResponse.whenDegraded();
    }

    public CouponPreviewResponse block(CouponPreviewRequest request, BlockException exception) {
        log.warn("营销服务熔断，订单继续且不使用优惠 userId={} skuId={} reason={}",
                request.userId(), request.skuId(), exception.getClass().getSimpleName());
        return CouponPreviewResponse.whenDegraded();
    }
}
