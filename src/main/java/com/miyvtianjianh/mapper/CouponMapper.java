package com.miyvtianjianh.mapper;

import com.miyvtianjianh.entity.Coupon;
import com.miyvtianjianh.entity.UserCoupon;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface CouponMapper {

    @Select("SELECT * FROM t_coupon WHERE status = 1 AND deleted = 0 " +
            "AND valid_from <= #{now} AND valid_to > #{now} " +
            "AND (total_stock = 0 OR issued_count < total_stock) " +
            "ORDER BY reduce_amount DESC")
    List<Coupon> listAvailable(@Param("now") LocalDateTime now);

    @Select("SELECT * FROM t_coupon WHERE id = #{id} AND status = 1 AND deleted = 0")
    Coupon selectById(@Param("id") Long id);

    @Select("SELECT * FROM t_user_coupon WHERE user_id = #{userId} AND status = 0 AND expire_time > #{now} ORDER BY expire_time ASC")
    List<UserCoupon> listMine(@Param("userId") Long userId, @Param("now") LocalDateTime now);

    @Select("SELECT * FROM t_user_coupon WHERE user_id = #{userId} AND (status <> 0 OR expire_time <= #{now}) ORDER BY expire_time DESC")
    List<UserCoupon> listExpired(@Param("userId") Long userId, @Param("now") LocalDateTime now);

    @Select("SELECT * FROM t_user_coupon WHERE user_id = #{userId} AND coupon_id = #{couponId} LIMIT 1")
    UserCoupon selectByUserAndCoupon(@Param("userId") Long userId, @Param("couponId") Long couponId);

    int insertUserCoupon(UserCoupon userCoupon);

    int incrementIssuedCount(@Param("couponId") Long couponId);

    @Select("SELECT * FROM t_coupon WHERE deleted = 0 ORDER BY id DESC LIMIT #{offset}, #{pageSize}")
    List<Coupon> listAdminPage(@Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM t_coupon WHERE deleted = 0")
    long countAdminAll();

    @Select("SELECT * FROM t_coupon WHERE id = #{id} AND deleted = 0")
    Coupon selectAdminById(@Param("id") Long id);

    int insertCoupon(Coupon coupon);

    int updateCoupon(Coupon coupon);

    int updateCouponStatus(@Param("id") Long id, @Param("status") Integer status);
    int softDeleteCoupon(@Param("id") Long id, @Param("now") long now);
}