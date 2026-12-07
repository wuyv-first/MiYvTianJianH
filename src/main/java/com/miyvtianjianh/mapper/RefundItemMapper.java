package com.miyvtianjianh.mapper;

import com.miyvtianjianh.entity.RefundItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RefundItemMapper {

    int batchInsert(@Param("list") List<RefundItem> items);

    List<RefundItem> listByRefundId(@Param("refundId") Long refundId);
}