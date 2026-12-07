package com.miyvtianjianh.mapper;

import com.miyvtianjianh.entity.Payment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PaymentMapper {

    int insert(Payment payment);

    Payment selectById(@Param("id") Long id);

    Payment selectByPayNo(@Param("payNo") String payNo);

    Payment selectByOrderId(@Param("orderId") Long orderId);

    Payment selectActiveByOrderId(@Param("orderId") Long orderId);

    int updateStatus(@Param("id") Long id, @Param("status") String status,
                     @Param("tradeNo") String tradeNo,
                     @Param("callbackRaw") String callbackRaw);

    int updateRefundStatus(@Param("id") Long id, @Param("status") String status,
                           @Param("tradeNo") String tradeNo);
}