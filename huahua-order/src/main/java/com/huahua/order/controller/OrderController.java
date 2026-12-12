package com.huahua.order.controller;

import com.huahua.common.core.result.Result;
import com.huahua.common.core.web.LoginUser;
import com.huahua.common.core.web.LoginUserResolver;
import com.huahua.order.dto.OrderCreateRequest;
import com.huahua.order.dto.OrderCreateResponse;
import com.huahua.order.dto.OrderView;
import com.huahua.order.service.OrderAppService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/order")
public class OrderController {

    private final OrderAppService orderAppService;
    private final LoginUserResolver loginUserResolver;

    public OrderController(OrderAppService orderAppService, LoginUserResolver loginUserResolver) {
        this.orderAppService = orderAppService;
        this.loginUserResolver = loginUserResolver;
    }

    @PostMapping
    public Result<OrderCreateResponse> create(@Valid @RequestBody OrderCreateRequest request,
                                               HttpServletRequest servletRequest) {
        LoginUser user = loginUserResolver.resolve(servletRequest);
        return Result.ok(orderAppService.submit(user, request));
    }

    @GetMapping("/result")
    public Result<OrderView> result(@RequestParam String idempotencyKey, HttpServletRequest servletRequest) {
        LoginUser user = loginUserResolver.resolve(servletRequest);
        return Result.ok(orderAppService.findResult(user, idempotencyKey));
    }

    @GetMapping("/my")
    public Result<List<OrderView>> my(HttpServletRequest servletRequest) {
        LoginUser user = loginUserResolver.resolve(servletRequest);
        return Result.ok(orderAppService.myOrders(user));
    }

    @GetMapping("/{orderNo}")
    public Result<OrderView> detail(@PathVariable String orderNo, HttpServletRequest servletRequest) {
        LoginUser user = loginUserResolver.resolve(servletRequest);
        return Result.ok(orderAppService.detail(user, orderNo));
    }

    @PostMapping("/{orderNo}/pay")
    public Result<OrderView> pay(@PathVariable String orderNo, HttpServletRequest servletRequest) {
        LoginUser user = loginUserResolver.resolve(servletRequest);
        return Result.ok(orderAppService.pay(user, orderNo));
    }
}
