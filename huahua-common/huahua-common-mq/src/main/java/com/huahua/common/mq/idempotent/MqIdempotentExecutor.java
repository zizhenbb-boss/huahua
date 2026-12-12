package com.huahua.common.mq.idempotent;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.StringUtils;

import java.time.Duration;

/**
 * 消费幂等。处理成功后写入 DONE；失败不写标记，交给 RocketMQ 重试。
 * 业务表唯一键仍然是最终防线。
 */
@Slf4j
public class MqIdempotentExecutor {

    private final StringRedisTemplate stringRedisTemplate;

    public MqIdempotentExecutor(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public void execute(String messageId, Runnable action) {
        if (!StringUtils.hasText(messageId)) {
            throw new IllegalArgumentException("messageId 不能为空");
        }
        String key = "mq:idem:" + messageId;
        String state = stringRedisTemplate.opsForValue().get(key);
        if ("DONE".equals(state)) {
            log.info("幂等命中，跳过重复消息 messageId={}", messageId);
            return;
        }
        action.run();
        stringRedisTemplate.opsForValue().set(key, "DONE", Duration.ofDays(1));
    }
}
