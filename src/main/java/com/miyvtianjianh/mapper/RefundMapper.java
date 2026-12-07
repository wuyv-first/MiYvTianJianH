package com.miyvtianjianh.mapper;

import com.miyvtianjianh.entity.Refund;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RefundMapper {

    int insert(Refund refund);

    Refund selectById(@Param("id") Long id);

    Refund selectByRefundNo(@Param("refundNo") String refundNo);

    Refund selectByOrderId(@Param("orderId") Long orderId);

    int updateById(Refund refund);

    long countByShop(@Param("shopId") Long shopId, @Param("status") String status);

    List<Refund> listPageByShop(@Param("shopId") Long shopId,
                                @Param("status") String status,
                                @Param("offset") int offset,
                                @Param("pageSize") int pageSize);
}