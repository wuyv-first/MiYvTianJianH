package com.miyvtianjianh.mapper;

import com.miyvtianjianh.entity.UserAddress;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserAddressMapper {

    @Select("SELECT * FROM t_user_address WHERE user_id = #{userId} AND deleted = 0 ORDER BY is_default DESC, created_time DESC")
    List<UserAddress> listByUser(@Param("userId") Long userId);

    @Select("SELECT * FROM t_user_address WHERE id = #{id} AND user_id = #{userId} AND deleted = 0")
    UserAddress selectByIdAndUser(@Param("id") Long id, @Param("userId") Long userId);

    int insert(UserAddress address);

    int update(UserAddress address);

    int softDelete(@Param("id") Long id, @Param("userId") Long userId, @Param("now") long now);

    int clearDefault(@Param("userId") Long userId);
}