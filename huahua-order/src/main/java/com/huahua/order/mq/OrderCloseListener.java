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
        topic = OrderTopics.CLOSE,
        consumerGroup = "huahua-order-close-consumer",
        selectorExpression = "*",
        maxReconsumeTimes = 3
)
public class OrderCloseListener implements RocketMQListener<String> {

    private final MqMessageCodec codec;
    private final MqIdempotentExecutor idempotentExecutor;
    private final OrderAppService orderAppService;

    public OrderCloseListener(MqMessageCodec codec,
                              MqIdempotentExecutor idempotentExecutor,
                              OrderAppService orderAppService) {
        this.codec = codec;
        this.idempotentExecutor = idempotentExecutor;
        this.orderAppService = orderAppService;
    }

    @Override
    public void onMessage(String json) {
        MqMessage<OrderClosePayload> message = codec.parse(json, OrderClosePayload.class);
        idempotentExecutor.execute(message.getMessageId(), () -> orderAppService.close(message.getPayload().orderNo()));
    }
}
