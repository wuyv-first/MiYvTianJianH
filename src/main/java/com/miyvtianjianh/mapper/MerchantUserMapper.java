package com.miyvtianjianh.mapper;

import com.miyvtianjianh.entity.MerchantUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MerchantUserMapper {

    MerchantUser selectById(@Param("id") Long id);

    MerchantUser selectByUsername(@Param("username") String username);

    MerchantUser selectByShopAndUser(@Param("shopId") Long shopId, @Param("userId") Long userId);

    int updateLastLoginTime(@Param("id") Long id);

    int updateProfile(@Param("id") Long id, @Param("realName") String realName);

    int updatePassword(@Param("id") Long id, @Param("passwordHash") String passwordHash);
}