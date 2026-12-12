package com.huahua.common.mq.producer;

import com.huahua.common.core.id.SnowflakeIdGenerator;
import com.huahua.common.mq.codec.MqMessageCodec;
import com.huahua.common.mq.model.MqMessage;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.client.producer.SendStatus;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.util.MimeTypeUtils;

public class MqProducer {

    private final RocketMQTemplate rocketMQTemplate;
    private final SnowflakeIdGenerator idGenerator;
    private final MqMessageCodec codec;

    public MqProducer(RocketMQTemplate rocketMQTemplate, SnowflakeIdGenerator idGenerator, MqMessageCodec codec) {
        this.rocketMQTemplate = rocketMQTemplate;
        this.idGenerator = idGenerator;
        this.codec = codec;
    }

    public String send(String topic, String tag, Object payload) {
        return doSend(topic, tag, payload, 0);
    }

    /**
     * @param delayLevel RocketMQ 固定延迟级别，4 约 30 秒，16 约 30 分钟
     */
    public String sendDelay(String topic, String tag, Object payload, int delayLevel) {
        return doSend(topic, tag, payload, delayLevel);
    }

    private String doSend(String topic, String tag, Object payload, int delayLevel) {
        MqMessage<Object> envelope = new MqMessage<>();
        envelope.setMessageId(String.valueOf(idGenerator.nextId()));
        envelope.setTopic(topic);
        envelope.setTag(tag);
        envelope.setBornTimestamp(System.currentTimeMillis());
        envelope.setPayload(payload);
        Message<String> message = MessageBuilder.withPayload(codec.write(envelope))
                .setHeader("KEYS", envelope.getMessageId())
                .setHeader("contentType", MimeTypeUtils.TEXT_PLAIN_VALUE)
                .build();
        String destination = topic + ":" + tag;
        SendResult result = delayLevel > 0
                ? rocketMQTemplate.syncSend(destination, message, 3000, delayLevel)
                : rocketMQTemplate.syncSend(destination, message, 3000);
        if (result == null || result.getSendStatus() != SendStatus.SEND_OK) {
            throw new IllegalStateException("消息发送失败: " + (result == null ? "null" : result.getSendStatus()));
        }
        return envelope.getMessageId();
    }
}
