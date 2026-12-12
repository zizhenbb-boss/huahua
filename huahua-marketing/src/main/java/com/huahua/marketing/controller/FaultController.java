package com.huahua.marketing.controller;

import com.huahua.common.core.result.Result;
import com.huahua.marketing.dto.FaultUpdateRequest;
import com.huahua.marketing.dto.FaultView;
import com.huahua.marketing.fault.FaultInjector;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/marketing/fault")
public class FaultController {

    private final FaultInjector faultInjector;

    public FaultController(FaultInjector faultInjector) {
        this.faultInjector = faultInjector;
    }

    @GetMapping
    public Result<FaultView> current() {
        return Result.ok(new FaultView(faultInjector.mode(), faultInjector.delayMs()));
    }

    @PutMapping
    public Result<FaultView> update(@Valid @RequestBody FaultUpdateRequest request) {
        faultInjector.update(request.mode(), request.delayMs());
        return Result.ok(new FaultView(faultInjector.mode(), faultInjector.delayMs()));
    }
}
