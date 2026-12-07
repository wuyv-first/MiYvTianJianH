package com.miyvtianjianh.mapper;

import com.miyvtianjianh.entity.UserCoupon;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface UserCouponMapper {

    @Select("SELECT * FROM t_user_coupon WHERE id = #{id} AND user_id = #{userId}")
    UserCoupon selectByIdAndUser(@Param("id") Long id, @Param("userId") Long userId);

    int updateById(UserCoupon userCoupon);
}