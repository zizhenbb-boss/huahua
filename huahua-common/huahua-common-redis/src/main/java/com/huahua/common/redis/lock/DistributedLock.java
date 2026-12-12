package com.huahua.common.redis.lock;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 基于 Redis 的分布式锁。key 是 SpEL，字符串字面量需要加单引号，例如 {@code 'stock:' + #skuId}。
 * 只对 Spring 代理调用的 public 方法生效。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface DistributedLock {

    String key();

    long waitSeconds() default 3;

    long leaseSeconds() default 10;
}
