package com.miyvtianjianh.mapper;

import com.miyvtianjianh.entity.ProductEmotion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ProductEmotionMapper {

    @Select("SELECT pe.* FROM t_product_emotion pe INNER JOIN t_product p ON p.id = pe.product_id " +
            "WHERE pe.emotion_tag = #{tag} AND pe.shop_id = #{shopId} AND pe.deleted = 0 AND p.status = 1 AND p.deleted = 0 " +
            "ORDER BY pe.weight DESC LIMIT #{limit}")
    List<ProductEmotion> listByEmotionTag(@Param("tag") String tag,
                                          @Param("shopId") Long shopId,
                                          @Param("limit") int limit);
}