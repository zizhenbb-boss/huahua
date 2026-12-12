package com.huahua.gateway.config;

import com.alibaba.csp.sentinel.adapter.gateway.common.SentinelGatewayConstants;
import com.alibaba.csp.sentinel.adapter.gateway.common.rule.GatewayFlowRule;
import com.alibaba.csp.sentinel.adapter.gateway.common.rule.GatewayRuleManager;
import com.alibaba.csp.sentinel.adapter.gateway.sc.callback.BlockRequestHandler;
import com.alibaba.csp.sentinel.adapter.gateway.sc.callback.GatewayCallbackManager;
import com.alibaba.csp.sentinel.slots.block.RuleConstant;
import com.huahua.common.core.result.Result;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.ServerResponse;

import java.util.HashSet;
import java.util.Set;

@Configuration
public class GatewaySentinelConfiguration {

    @PostConstruct
    public void init() {
        Set<GatewayFlowRule> rules = new HashSet<>();
        rules.add(qps("huahua-auth", 100));
        rules.add(qps("huahua-product", 200));
        rules.add(qps("huahua-order", 100));
        rules.add(qps("huahua-marketing", 50));
        GatewayRuleManager.loadRules(rules);

        BlockRequestHandler handler = (exchange, throwable) -> ServerResponse.status(HttpStatus.TOO_MANY_REQUESTS)
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(Result.fail(429, "请求过于频繁，请稍后重试")));
        GatewayCallbackManager.setBlockHandler(handler);
    }

    private GatewayFlowRule qps(String routeId, double count) {
        return new GatewayFlowRule(routeId)
                .setResourceMode(SentinelGatewayConstants.RESOURCE_MODE_ROUTE_ID)
                .setGrade(RuleConstant.FLOW_GRADE_QPS)
                .setCount(count)
                .setIntervalSec(1);
    }
}
