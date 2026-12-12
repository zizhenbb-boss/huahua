package com.huahua.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.huahua.product.entity.ProductEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface ProductMapper extends BaseMapper<ProductEntity> {

    @Update("UPDATE t_product SET stock = stock - #{quantity}, update_time = NOW() WHERE id = #{id} AND stock >= #{quantity}")
    int deductStock(@Param("id") Long id, @Param("quantity") Integer quantity);

    @Update("UPDATE t_product SET stock = stock + #{quantity}, update_time = NOW() WHERE id = #{id}")
    int restoreStock(@Param("id") Long id, @Param("quantity") Integer quantity);
}
