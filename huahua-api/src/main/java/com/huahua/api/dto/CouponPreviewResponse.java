package com.huahua.api.dto;

public record CouponPreviewResponse(long discountAmount, String couponName, boolean degraded) {

    public static CouponPreviewResponse whenDegraded() {
        return new CouponPreviewResponse(0L, null, true);
    }

    public static CouponPreviewResponse none() {
        return new CouponPreviewResponse(0L, null, false);
    }
}
