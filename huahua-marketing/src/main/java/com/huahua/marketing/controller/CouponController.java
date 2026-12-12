package com.huahua.marketing.controller;

import com.huahua.api.dto.CouponPreviewRequest;
import com.huahua.api.dto.CouponPreviewResponse;
import com.huahua.common.core.result.Result;
import com.huahua.common.core.web.LoginUser;
import com.huahua.common.core.web.LoginUserResolver;
import com.huahua.marketing.entity.CouponEntity;
import com.huahua.marketing.service.CouponService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/marketing/coupon")
public class CouponController {

    private final CouponService couponService;
    private final LoginUserResolver loginUserResolver;

    public CouponController(CouponService couponService, LoginUserResolver loginUserResolver) {
        this.couponService = couponService;
        this.loginUserResolver = loginUserResolver;
    }

    @PostMapping("/preview")
    public Result<CouponPreviewResponse> preview(@Valid @RequestBody CouponPreviewRequest request) {
        return Result.ok(couponService.preview(request));
    }

    @GetMapping("/available")
    public Result<List<CouponEntity>> available(HttpServletRequest request) {
        LoginUser user = loginUserResolver.resolve(request);
        return Result.ok(couponService.available(user.userId()));
    }
}
