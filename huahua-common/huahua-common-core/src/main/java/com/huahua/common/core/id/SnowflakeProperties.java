package com.huahua.common.core.id;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "huahua.snowflake")
public class SnowflakeProperties {

    /**
     * 工作节点，范围 0-31。同一数据中心内的多个实例必须不同。
     */
    private long workerId = 1;

    /**
     * 数据中心，范围 0-31。商品、订单、营销默认使用不同数据中心。
     */
    private long datacenterId = 1;
}
