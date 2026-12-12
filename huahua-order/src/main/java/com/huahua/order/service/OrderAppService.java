package com.huahua.order.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.huahua.api.dto.CouponPreviewRequest;
import com.huahua.api.dto.CouponPreviewResponse;
import com.huahua.api.dto.ProductResponse;
import com.huahua.api.dto.StockDeductRequest;
import com.huahua.api.dto.StockDeductResponse;
import com.huahua.api.feign.ProductQueryClient;
import com.huahua.api.feign.ProductStockClient;
import com.huahua.common.core.exception.BusinessException;
import com.huahua.common.core.id.SnowflakeIdGenerator;
import com.huahua.common.core.result.Result;
import com.huahua.common.core.web.LoginUser;
import com.huahua.common.mq.producer.MqProducer;
import com.huahua.common.redis.lock.DistributedLock;
import com.huahua.order.config.OrderProperties;
import com.huahua.order.dto.OrderCreateRequest;
import com.huahua.order.dto.OrderCreateResponse;
import com.huahua.order.dto.OrderView;
import com.huahua.order.entity.OrderEntity;
import com.huahua.order.mapper.OrderMapper;
import com.huahua.order.mq.OrderClosePayload;
import com.huahua.order.mq.OrderCreatePayload;
import com.huahua.order.mq.OrderTopics;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class OrderAppService {

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final MqProducer mqProducer;
    private final OrderMapper orderMapper;
    private final ProductQueryClient productQueryClient;
    private final ProductStockClient productStockClient;
    private final MarketingFacade marketingFacade;
    private final SnowflakeIdGenerator idGenerator;
    private final OrderProperties orderProperties;

    public OrderAppService(StringRedisTemplate stringRedisTemplate,
                           ObjectMapper objectMapper,
                           MqProducer mqProducer,
                           OrderMapper orderMapper,
                           ProductQueryClient productQueryClient,
                           ProductStockClient productStockClient,
                           MarketingFacade marketingFacade,
                           SnowflakeIdGenerator idGenerator,
                           OrderProperties orderProperties) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.objectMapper = objectMapper;
        this.mqProducer = mqProducer;
        this.orderMapper = orderMapper;
        this.productQueryClient = productQueryClient;
        this.productStockClient = productStockClient;
        this.marketingFacade = marketingFacade;
        this.idGenerator = idGenerator;
        this.orderProperties = orderProperties;
    }

    @DistributedLock(key = "'order:api:' + #user.userId() + ':' + #request.idempotencyKey()",
            waitSeconds = 8, leaseSeconds = 15)
    public OrderCreateResponse submit(LoginUser user, OrderCreateRequest request) {
        String cacheKey = cacheKey(user.userId(), request.idempotencyKey());
        OrderCreateResponse cached = readCache(cacheKey);
        if (cached != null) {
            return cached;
        }
        OrderCreatePayload payload = new OrderCreatePayload(
                user.userId(), user.username(), request.skuId(), request.quantity(), request.idempotencyKey());
        String messageId = mqProducer.send(OrderTopics.CREATE, "create", payload);
        OrderCreateResponse response = new OrderCreateResponse(messageId, request.idempotencyKey(), "QUEUING");
        writeCache(cacheKey, response);
        return response;
    }

    @DistributedLock(key = "'order:consume:' + #payload.idempotencyKey()", waitSeconds = 8, leaseSeconds = 30)
    public void createFromMq(OrderCreatePayload payload) {
        if (payload.quantity() == null || payload.quantity() < 1 || payload.idempotencyKey() == null) {
            log.warn("丢弃非法下单消息 payload={}", payload);
            return;
        }
        if (findByKey(payload.idempotencyKey()) != null) {
            return;
        }
        ProductResponse product = loadProduct(payload.skuId());
        if (product == null) {
            return;
        }
        long amount = product.price() * payload.quantity();
        CouponPreviewResponse coupon = marketingFacade.preview(
                new CouponPreviewRequest(payload.userId(), payload.skuId(), amount));
        if (product.status() == null || product.status() != 1) {
            save(payload, product, coupon, amount, "REJECTED");
            return;
        }
        Result<StockDeductResponse> stock = productStockClient.deduct(
                new StockDeductRequest(payload.skuId(), payload.quantity(), null));
        if (stock == null) {
            throw new IllegalStateException("扣减库存无响应");
        }
        if (stock.getCode() == 400) {
            throw new IllegalStateException(stock.getMessage());
        }
        if (stock.getCode() == 409 || stock.getCode() == 404) {
            save(payload, product, coupon, amount, "SOLD_OUT");
            return;
        }
        if (stock.getCode() != 200) {
            throw new IllegalStateException(stock.getMessage());
        }
        OrderEntity order = save(payload, product, coupon, amount, "UNPAID");
        if (order == null) {
            return;
        }
        try {
            mqProducer.sendDelay(OrderTopics.CLOSE, "close", new OrderClosePayload(order.getOrderNo()),
                    orderProperties.getCloseDelayLevel());
        } catch (RuntimeException exception) {
            log.error("发送关单消息失败 orderNo={}", order.getOrderNo(), exception);
        }
    }

    public void close(String orderNo) {
        OrderEntity order = orderMapper.selectOne(new LambdaQueryWrapper<OrderEntity>()
                .eq(OrderEntity::getOrderNo, orderNo));
        if (order == null || !"UNPAID".equals(order.getStatus())) {
            return;
        }
        String restoredKey = "order:stock-restored:" + orderNo;
        Boolean first = stringRedisTemplate.opsForValue().setIfAbsent(restoredKey, "1", Duration.ofDays(1));
        if (Boolean.TRUE.equals(first)) {
            Result<StockDeductResponse> result = productStockClient.restore(
                    new StockDeductRequest(order.getSkuId(), order.getQuantity(), orderNo));
            if (result == null || result.getCode() != 200) {
                stringRedisTemplate.delete(restoredKey);
                throw new IllegalStateException("归还库存失败");
            }
        }
        orderMapper.closeIfUnpaid(orderNo);
    }

    public OrderView pay(LoginUser user, String orderNo) {
        int rows = orderMapper.payIfUnpaid(orderNo, user.userId());
        if (rows == 0) {
            throw new BusinessException(409, "订单不可支付");
        }
        return OrderView.from(requireOwned(user, orderNo));
    }

    public OrderView detail(LoginUser user, String orderNo) {
        return OrderView.from(requireOwned(user, orderNo));
    }

    public OrderView findResult(LoginUser user, String idempotencyKey) {
        OrderEntity order = orderMapper.selectOne(new LambdaQueryWrapper<OrderEntity>()
                .eq(OrderEntity::getUserId, user.userId())
                .eq(OrderEntity::getIdempotencyKey, idempotencyKey));
        if (order == null) {
            return OrderView.queuing(idempotencyKey);
        }
        return OrderView.from(order);
    }

    public List<OrderView> myOrders(LoginUser user) {
        return orderMapper.selectList(new LambdaQueryWrapper<OrderEntity>()
                        .eq(OrderEntity::getUserId, user.userId())
                        .orderByDesc(OrderEntity::getId))
                .stream()
                .map(OrderView::from)
                .toList();
    }

    private OrderEntity save(OrderCreatePayload payload, ProductResponse product,
                             CouponPreviewResponse coupon, long amount, String status) {
        long discount = "UNPAID".equals(status)
                ? Math.min(Math.max(coupon.discountAmount(), 0L), amount)
                : 0L;
        LocalDateTime now = LocalDateTime.now();
        long id = idGenerator.nextId();
        OrderEntity order = new OrderEntity();
        order.setId(id);
        order.setOrderNo("H" + id);
        order.setUserId(payload.userId());
        order.setSkuId(payload.skuId());
        order.setQuantity(payload.quantity());
        order.setAmount(amount);
        order.setDiscountAmount(discount);
        order.setPayAmount(amount - discount);
        order.setStatus(status);
        order.setIdempotencyKey(payload.idempotencyKey());
        order.setMarketingDegraded(coupon.degraded());
        order.setCreateTime(now);
        order.setUpdateTime(now);
        try {
            orderMapper.insert(order);
            return order;
        } catch (DuplicateKeyException exception) {
            if ("UNPAID".equals(status)) {
                restoreQuietly(payload);
            }
            log.info("订单已存在 idempotencyKey={}", payload.idempotencyKey());
            return null;
        } catch (RuntimeException exception) {
            if ("UNPAID".equals(status)) {
                restoreQuietly(payload);
            }
            throw exception;
        }
    }

    private void restoreQuietly(OrderCreatePayload payload) {
        try {
            productStockClient.restore(new StockDeductRequest(payload.skuId(), payload.quantity(), null));
        } catch (RuntimeException exception) {
            log.error("回滚库存失败 skuId={}", payload.skuId(), exception);
        }
    }

    private ProductResponse loadProduct(Long skuId) {
        try {
            Result<ProductResponse> result = productQueryClient.detail(skuId);
            if (result == null || result.getCode() != 200 || result.getData() == null) {
                throw new IllegalStateException(result == null ? "查询商品失败" : result.getMessage());
            }
            return result.getData();
        } catch (FeignException.NotFound exception) {
            log.warn("商品不存在，结束消费 skuId={}", skuId);
            return null;
        }
    }

    private OrderEntity findByKey(String idempotencyKey) {
        return orderMapper.selectOne(new LambdaQueryWrapper<OrderEntity>()
                .eq(OrderEntity::getIdempotencyKey, idempotencyKey));
    }

    private OrderEntity requireOwned(LoginUser user, String orderNo) {
        OrderEntity order = orderMapper.selectOne(new LambdaQueryWrapper<OrderEntity>()
                .eq(OrderEntity::getOrderNo, orderNo)
                .eq(OrderEntity::getUserId, user.userId()));
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        return order;
    }

    private String cacheKey(Long userId, String idempotencyKey) {
        return "order:api:" + userId + ":" + idempotencyKey;
    }

    private OrderCreateResponse readCache(String cacheKey) {
        String json = stringRedisTemplate.opsForValue().get(cacheKey);
        if (json == null) {
            return null;
        }
        try {
            return objectMapper.readValue(json, OrderCreateResponse.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("读取下单幂等结果失败", exception);
        }
    }

    private void writeCache(String cacheKey, OrderCreateResponse response) {
        try {
            stringRedisTemplate.opsForValue().set(cacheKey, objectMapper.writeValueAsString(response), Duration.ofHours(24));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("写入下单幂等结果失败", exception);
        }
    }
}
