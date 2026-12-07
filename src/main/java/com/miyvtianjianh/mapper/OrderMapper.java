package com.miyvtianjianh.mapper;

import com.miyvtianjianh.entity.OrderInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OrderMapper {

    int insert(OrderInfo order);

    OrderInfo selectById(@Param("id") Long id);

    OrderInfo selectByOrderNo(@Param("orderNo") String orderNo);

    OrderInfo selectByIdForUpdate(@Param("id") Long id);

    int updateById(OrderInfo order);

    int updateStatus(@Param("id") Long id, @Param("status") String status,
                     @Param("oldStatus") String oldStatus, @Param("version") Integer version);

    long countByUser(@Param("userId") Long userId, @Param("status") String status);

    List<OrderInfo> listPageByUser(@Param("userId") Long userId,
                                   @Param("status") String status,
                                   @Param("offset") int offset,
                                   @Param("pageSize") int pageSize);

    long countByShop(@Param("shopId") Long shopId, @Param("status") String status,
                     @Param("keyword") String keyword, @Param("start") LocalDateTime start,
                     @Param("end") LocalDateTime end);

    List<OrderInfo> listPageByShop(@Param("shopId") Long shopId, @Param("status") String status,
                                   @Param("keyword") String keyword, @Param("start") LocalDateTime start,
                                   @Param("end") LocalDateTime end,
                                   @Param("offset") int offset, @Param("pageSize") int pageSize);

    long countTodayByShop(@Param("shopId") Long shopId,
                          @Param("start") LocalDateTime start,
                          @Param("end") LocalDateTime end);

    BigDecimal sumTodaySalesByShop(@Param("shopId") Long shopId,
                                   @Param("start") LocalDateTime start,
                                   @Param("end") LocalDateTime end);

    List<OrderInfo> listDeliveringBefore(@Param("before") LocalDateTime before,
                                         @Param("limit") int limit);

    int autoConfirm(@Param("id") Long id);

    List<OrderInfo> listPendingExpired(@Param("now") LocalDateTime now,
                                       @Param("limit") int limit);

    int closeExpired(@Param("id") Long id);

    List<java.util.Map<String, Object>> sumDailyByShop(@Param("shopId") Long shopId,
                                                       @Param("start") LocalDateTime start);

    List<java.util.Map<String, Object>> rankProductsByShop(@Param("shopId") Long shopId,
                                                           @Param("start") LocalDateTime start,
                                                           @Param("limit") int limit);

    BigDecimal sumRevenueByShop(@Param("shopId") Long shopId, @Param("start") LocalDateTime start);

    long countPaidByShop(@Param("shopId") Long shopId, @Param("start") LocalDateTime start);

    List<java.util.Map<String, Object>> listCustomersByShop(@Param("shopId") Long shopId,
                                                            @Param("offset") int offset,
                                                            @Param("pageSize") int pageSize);

    long countCustomersByShop(@Param("shopId") Long shopId);

    int updateRefundAmounts(@Param("id") Long id,
                            @Param("refundingAmount") BigDecimal refundingAmount,
                            @Param("refundedAmount") BigDecimal refundedAmount);

    int closeByRefund(@Param("id") Long id, @Param("reason") String reason);

    long countMonthByShop(@Param("shopId") Long shopId, @Param("start") LocalDateTime start);

    BigDecimal sumMonthSalesByShop(@Param("shopId") Long shopId, @Param("start") LocalDateTime start);
}