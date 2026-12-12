package com.huahua.common.mq.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.huahua.common.core.id.SnowflakeIdGenerator;
import com.huahua.common.mq.codec.MqMessageCodec;
import com.huahua.common.mq.idempotent.MqIdempotentExecutor;
import com.huahua.common.mq.producer.MqProducer;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;

@AutoConfiguration
@ConditionalOnClass(RocketMQTemplate.class)
public class HuahuaMqAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public MqMessageCodec mqMessageCodec(ObjectMapper objectMapper) {
        return new MqMessageCodec(objectMapper);
    }

    @Bean
    @ConditionalOnMissingBean
    public MqProducer mqProducer(RocketMQTemplate rocketMQTemplate,
                                 SnowflakeIdGenerator idGenerator,
                                 MqMessageCodec mqMessageCodec) {
        return new MqProducer(rocketMQTemplate, idGenerator, mqMessageCodec);
    }

    @Bean
    @ConditionalOnMissingBean
    public MqIdempotentExecutor mqIdempotentExecutor(StringRedisTemplate stringRedisTemplate) {
        return new MqIdempotentExecutor(stringRedisTemplate);
    }
}
