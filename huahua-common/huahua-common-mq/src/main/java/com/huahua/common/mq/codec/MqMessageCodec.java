package com.huahua.common.mq.codec;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.huahua.common.mq.model.MqMessage;

import java.io.IOException;

public class MqMessageCodec {

    private final ObjectMapper objectMapper;

    public MqMessageCodec(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String write(MqMessage<?> message) {
        try {
            return objectMapper.writeValueAsString(message);
        } catch (IOException exception) {
            throw new IllegalStateException("消息序列化失败", exception);
        }
    }

    public <T> MqMessage<T> parse(String json, Class<T> payloadType) {
        try {
            JsonNode node = objectMapper.readTree(json);
            MqMessage<T> message = new MqMessage<>();
            message.setMessageId(text(node, "messageId"));
            message.setTopic(text(node, "topic"));
            message.setTag(text(node, "tag"));
            message.setBornTimestamp(node.path("bornTimestamp").asLong());
            JsonNode payload = node.get("payload");
            if (payload != null && !payload.isNull()) {
                message.setPayload(objectMapper.treeToValue(payload, payloadType));
            }
            return message;
        } catch (IOException exception) {
            throw new IllegalStateException("消息反序列化失败", exception);
        }
    }

    private String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) {
            return null;
        }
        return value.asText();
    }
}
