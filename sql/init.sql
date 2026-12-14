-- 商品、订单、优惠券共用库。认证中心不落库，压测用户由令牌接口直接签发。
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS huahua DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE huahua;

CREATE TABLE IF NOT EXISTS t_product (
    id          BIGINT       NOT NULL COMMENT '商品 ID',
    name        VARCHAR(128) NOT NULL COMMENT '商品名称',
    price       BIGINT       NOT NULL COMMENT '价格，单位分',
    stock       INT          NOT NULL COMMENT '数据库库存',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1 上架 0 下架',
    create_time DATETIME     NOT NULL,
    update_time DATETIME     NOT NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='商品';

CREATE TABLE IF NOT EXISTS t_order (
    id                 BIGINT      NOT NULL COMMENT '订单 ID',
    order_no           VARCHAR(64) NOT NULL COMMENT '订单号',
    user_id            BIGINT      NOT NULL COMMENT '用户 ID',
    sku_id             BIGINT      NOT NULL COMMENT '商品 ID',
    quantity           INT         NOT NULL COMMENT '数量',
    amount             BIGINT      NOT NULL COMMENT '原价，单位分',
    discount_amount    BIGINT      NOT NULL DEFAULT 0 COMMENT '优惠金额，单位分',
    pay_amount         BIGINT      NOT NULL COMMENT '应付金额，单位分',
    status             VARCHAR(32) NOT NULL COMMENT 'UNPAID/PAID/CLOSED/SOLD_OUT/REJECTED',
    idempotency_key    VARCHAR(64) NOT NULL COMMENT '下单幂等键',
    marketing_degraded TINYINT     NOT NULL DEFAULT 0 COMMENT '1 表示营销降级，未使用优惠',
    create_time        DATETIME    NOT NULL,
    update_time        DATETIME    NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    UNIQUE KEY uk_idempotency (idempotency_key),
    KEY idx_user_id (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='订单';

CREATE TABLE IF NOT EXISTS t_coupon (
    id               BIGINT       NOT NULL COMMENT '优惠券 ID',
    name             VARCHAR(128) NOT NULL COMMENT '券名称',
    user_id          BIGINT       NOT NULL COMMENT '0 表示平台券，所有用户可用',
    discount_amount  BIGINT       NOT NULL COMMENT '减免金额，单位分',
    threshold_amount BIGINT       NOT NULL DEFAULT 0 COMMENT '使用门槛，单位分',
    status           VARCHAR(32)  NOT NULL COMMENT 'AVAILABLE/USED',
    create_time      DATETIME     NOT NULL,
    update_time      DATETIME     NOT NULL,
    PRIMARY KEY (id),
    KEY idx_user_id (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='优惠券';

INSERT INTO t_product (id, name, price, stock, status, create_time, update_time)
SELECT 1001, '花花秒杀示例商品', 9900, 100, 1, NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_product WHERE id = 1001);

INSERT INTO t_coupon (id, name, user_id, discount_amount, threshold_amount, status, create_time, update_time)
SELECT 2001, '满 10 减 5', 0, 500, 1000, 'AVAILABLE', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM t_coupon WHERE id = 2001);
