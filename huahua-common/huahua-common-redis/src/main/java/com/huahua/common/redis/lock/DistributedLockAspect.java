package com.huahua.common.redis.lock;

import com.huahua.common.core.exception.BusinessException;
import com.huahua.common.redis.script.LuaScriptLoader;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.core.DefaultParameterNameDiscoverer;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Slf4j
@Aspect
public class DistributedLockAspect {

    private static final ExpressionParser PARSER = new SpelExpressionParser();
    private static final DefaultParameterNameDiscoverer NAME_DISCOVERER = new DefaultParameterNameDiscoverer();

    private final StringRedisTemplate stringRedisTemplate;
    private final LuaScriptLoader luaScriptLoader;

    public DistributedLockAspect(StringRedisTemplate stringRedisTemplate, LuaScriptLoader luaScriptLoader) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.luaScriptLoader = luaScriptLoader;
    }

    @Around("@annotation(distributedLock)")
    public Object around(ProceedingJoinPoint joinPoint, DistributedLock distributedLock) throws Throwable {
        String redisKey = "lock:" + resolveKey(joinPoint, distributedLock.key());
        String token = UUID.randomUUID().toString();
        long deadline = System.nanoTime() + Duration.ofSeconds(distributedLock.waitSeconds()).toNanos();
        while (!tryLock(redisKey, token, distributedLock.leaseSeconds())) {
            if (System.nanoTime() >= deadline) {
                throw new BusinessException(429, "系统繁忙，请稍后重试");
            }
            if (!sleepBriefly()) {
                throw new BusinessException(429, "系统繁忙，请稍后重试");
            }
        }
        try {
            return joinPoint.proceed();
        } finally {
            unlock(redisKey, token);
        }
    }

    private boolean tryLock(String key, String token, long leaseSeconds) {
        Boolean locked = stringRedisTemplate.opsForValue()
                .setIfAbsent(key, token, Duration.ofSeconds(leaseSeconds));
        return Boolean.TRUE.equals(locked);
    }

    private void unlock(String key, String token) {
        try {
            luaScriptLoader.executeLong("unlock", List.of(key), token);
        } catch (RuntimeException exception) {
            log.warn("释放分布式锁失败 key={}", key, exception);
        }
    }

    private String resolveKey(ProceedingJoinPoint joinPoint, String expression) {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        StandardEvaluationContext context = new StandardEvaluationContext();
        String[] names = NAME_DISCOVERER.getParameterNames(method);
        Object[] args = joinPoint.getArgs();
        if (names != null) {
            for (int i = 0; i < names.length && i < args.length; i++) {
                context.setVariable(names[i], args[i]);
            }
        }
        String key = PARSER.parseExpression(expression).getValue(context, String.class);
        if (key == null || key.isBlank()) {
            throw new BusinessException("分布式锁 key 为空");
        }
        return key;
    }

    private boolean sleepBriefly() {
        try {
            Thread.sleep(50L);
            return true;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
