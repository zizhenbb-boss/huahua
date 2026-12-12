package com.huahua.marketing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.huahua.api.dto.CouponPreviewRequest;
import com.huahua.api.dto.CouponPreviewResponse;
import com.huahua.marketing.entity.CouponEntity;
import com.huahua.marketing.fault.FaultInjector;
import com.huahua.marketing.mapper.CouponMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CouponService {

    private final CouponMapper couponMapper;
    private final FaultInjector faultInjector;

    public CouponService(CouponMapper couponMapper, FaultInjector faultInjector) {
        this.couponMapper = couponMapper;
        this.faultInjector = faultInjector;
    }

    public CouponPreviewResponse preview(CouponPreviewRequest request) {
        faultInjector.inject();
        CouponEntity coupon = couponMapper.selectOne(new LambdaQueryWrapper<CouponEntity>()
                .in(CouponEntity::getUserId, List.of(0L, request.userId()))
                .eq(CouponEntity::getStatus, "AVAILABLE")
                .le(CouponEntity::getThresholdAmount, request.amount())
                .orderByDesc(CouponEntity::getDiscountAmount)
                .last("limit 1"));
        if (coupon == null) {
            return CouponPreviewResponse.none();
        }
        return new CouponPreviewResponse(coupon.getDiscountAmount(), coupon.getName(), false);
    }

    public List<CouponEntity> available(Long userId) {
        faultInjector.inject();
        return couponMapper.selectList(new LambdaQueryWrapper<CouponEntity>()
                .in(CouponEntity::getUserId, List.of(0L, userId))
                .eq(CouponEntity::getStatus, "AVAILABLE")
                .orderByDesc(CouponEntity::getDiscountAmount));
    }
}
