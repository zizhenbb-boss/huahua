package com.huahua.order.mq;

import com.huahua.common.mq.codec.MqMessageCodec;
import com.huahua.common.mq.idempotent.MqIdempotentExecutor;
import com.huahua.common.mq.model.MqMessage;
import com.huahua.order.service.OrderAppService;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

@Component
@RocketMQMessageListener(
        topic = OrderTopics.CREATE,
        consumerGroup = "huahua-order-create-consumer",
        selectorExpression = "*",
        maxReconsumeTimes = 3
)
public class OrderCreateListener implements RocketMQListener<String> {

    private final MqMessageCodec codec;
    private final MqIdempotentExecutor idempotentExecutor;
    private final OrderAppService orderAppService;

    public OrderCreateListener(MqMessageCodec codec,
                               MqIdempotentExecutor idempotentExecutor,
                               OrderAppService orderAppService) {
        this.codec = codec;
        this.idempotentExecutor = idempotentExecutor;
        this.orderAppService = orderAppService;
    }

    @Override
    public void onMessage(String json) {
        MqMessage<OrderCreatePayload> message = codec.parse(json, OrderCreatePayload.class);
        idempotentExecutor.execute(message.getMessageId(), () -> orderAppService.createFromMq(message.getPayload()));
    }
}
