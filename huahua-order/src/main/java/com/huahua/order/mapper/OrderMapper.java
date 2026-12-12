package com.huahua.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huahua.order.entity.OrderEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface OrderMapper extends BaseMapper<OrderEntity> {

    @Update("UPDATE t_order SET status = 'CLOSED', update_time = NOW() WHERE order_no = #{orderNo} AND status = 'UNPAID'")
    int closeIfUnpaid(@Param("orderNo") String orderNo);

    @Update("UPDATE t_order SET status = 'PAID', update_time = NOW() WHERE order_no = #{orderNo} AND user_id = #{userId} AND status = 'UNPAID'")
    int payIfUnpaid(@Param("orderNo") String orderNo, @Param("userId") Long userId);
}
