package com.miyvtianjianh.mapper;

import com.miyvtianjianh.dto.resp.DailyItemRow;
import com.miyvtianjianh.dto.resp.ProductConsumptionResp;
import com.miyvtianjianh.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface OrderItemMapper {

    int batchInsert(@Param("list") List<OrderItem> items);

    List<OrderItem> listByOrderId(@Param("orderId") Long orderId);

    OrderItem selectById(@Param("id") Long id);

    @Select("SELECT COALESCE(SUM(i.quantity), 0) FROM t_order_item i " +
            "JOIN t_order_info o ON o.id = i.order_id " +
            "WHERE i.user_id = #{userId} AND o.deleted = 0 AND o.status IN ('PAID','DELIVERING','COMPLETED')")
    long sumPaidCups(@Param("userId") Long userId);

    @Select("SELECT COUNT(DISTINCT o.id) FROM t_order_info o " +
            "WHERE o.user_id = #{userId} AND o.deleted = 0 " +
            "AND o.status IN ('PAID','DELIVERING','COMPLETED')")
    long countConsumptionOrders(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM t_order_item i " +
            "JOIN t_order_info o ON o.id = i.order_id " +
            "WHERE i.user_id = #{userId} AND o.deleted = 0 AND o.status = 'COMPLETED' AND i.commented = 0")
    long countPendingComment(@Param("userId") Long userId);

    BigDecimal sumPaidAmount(@Param("userId") Long userId);

    List<ProductConsumptionResp> listProductConsumption(@Param("userId") Long userId);

    List<DailyItemRow> listDailyItems(@Param("userId") Long userId);

    int updateRefundStatus(@Param("id") Long id, @Param("refundStatus") Integer refundStatus,
                           @Param("refundId") Long refundId);

    int updateCommentStatus(@Param("id") Long id, @Param("commentStatus") Integer commentStatus,
                            @Param("commentId") Long commentId);
}