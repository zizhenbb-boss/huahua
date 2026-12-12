package com.huahua.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_order")
public class OrderEntity {

    @TableId(type = IdType.INPUT)
    private Long id;
    private String orderNo;
    private Long userId;
    private Long skuId;
    private Integer quantity;
    private Long amount;
    private Long discountAmount;
    private Long payAmount;
    private String status;
    private String idempotencyKey;
    private Boolean marketingDegraded;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
