package com.miyvtianjianh.mapper;

import com.miyvtianjianh.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {

    @Select("SELECT * FROM t_user WHERE id = #{id} AND deleted = 0")
    User selectById(@Param("id") Long id);

    @Select("SELECT * FROM t_user WHERE phone_hash = #{phoneHash} AND deleted = 0 LIMIT 1")
    User selectByPhoneHash(@Param("phoneHash") String phoneHash);

    @Select("SELECT * FROM t_user WHERE wechat_openid = #{openid} AND deleted = 0 LIMIT 1")
    User selectByWechatOpenid(@Param("openid") String openid);

    int insert(User user);

    int update(User user);
}