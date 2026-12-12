package com.huahua.common.mq.model;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 统一消息信封。payload 由各业务定义，消费端按已知类型还原。
 */
@Data
public class MqMessage<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String messageId;
    private String topic;
    private String tag;
    private long bornTimestamp;
    private T payload;
}
