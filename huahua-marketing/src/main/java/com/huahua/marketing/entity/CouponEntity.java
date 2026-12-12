package com.huahua.marketing.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_coupon")
public class CouponEntity {

    @TableId(type = IdType.INPUT)
    private Long id;
    private String name;
    private Long userId;
    private Long discountAmount;
    private Long thresholdAmount;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
