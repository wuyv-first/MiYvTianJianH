package com.miyvtianjianh.mapper;

import com.miyvtianjianh.entity.Shop;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ShopMapper {

    @Select("SELECT * FROM t_shop WHERE status = 1 AND deleted = 0 ORDER BY id ASC LIMIT 1")
    Shop selectDefaultShop();

    @Select("SELECT * FROM t_shop WHERE id = #{id} AND deleted = 0")
    Shop selectById(Long id);
}