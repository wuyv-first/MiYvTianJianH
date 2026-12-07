package com.miyvtianjianh.mapper;

import com.miyvtianjianh.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CategoryMapper {

    @Select("SELECT * FROM t_category WHERE shop_id = #{shopId} AND status = 1 AND deleted = 0 ORDER BY sort_no ASC, id ASC")
    List<Category> listByShop(Long shopId);

    @Select("SELECT * FROM t_category WHERE id = #{id} AND shop_id = #{shopId} AND deleted = 0")
    Category selectByIdAndShop(@Param("id") Long id, @Param("shopId") Long shopId);
}