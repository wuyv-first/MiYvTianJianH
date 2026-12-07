package com.miyvtianjianh.mapper;

import com.miyvtianjianh.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ProductMapper {

    @Select("SELECT * FROM t_product WHERE shop_id = #{shopId} AND status = 1 AND deleted = 0 ORDER BY sold_count DESC LIMIT #{limit}")
    List<Product> listHot(@Param("shopId") Long shopId, @Param("limit") int limit);

    @Select("SELECT p.* FROM t_product p INNER JOIN t_product_emotion pe ON pe.product_id = p.id AND pe.deleted = 0 " +
            "WHERE p.shop_id = #{shopId} AND p.status = 1 AND p.deleted = 0 AND pe.emotion_tag = #{tag} " +
            "ORDER BY pe.weight DESC, p.sold_count DESC LIMIT #{limit}")
    List<Product> listByEmotion(@Param("shopId") Long shopId,
                                @Param("tag") String tag,
                                @Param("limit") int limit);
    @Select("SELECT * FROM t_product WHERE id = #{id} AND deleted = 0")
    Product selectById(@Param("id") Long id);

    @Select("SELECT * FROM t_product WHERE id = #{id} AND shop_id = #{shopId} AND status = 1 AND deleted = 0")
    Product selectByIdAndShop(@Param("id") Long id, @Param("shopId") Long shopId);

    @Select("<script>" +
            "SELECT DISTINCT p.* FROM t_product p " +
            "<if test='categoryId != null'>LEFT JOIN t_product_category pc ON pc.product_id = p.id</if> " +
            "WHERE p.shop_id = #{shopId} AND p.status = 1 AND p.deleted = 0 " +
            "<if test='categoryId != null'>AND (p.category_id = #{categoryId} OR pc.category_id = #{categoryId})</if> " +
            "<if test='keyword != null and keyword != \"\"'>AND p.name LIKE CONCAT('%',#{keyword},'%')</if> " +
            "<if test='emotionTag != null and emotionTag != \"\"'>AND FIND_IN_SET(#{emotionTag}, p.emotion_tags)</if> " +
            "ORDER BY p.id DESC LIMIT #{offset}, #{pageSize}</script>")
    List<Product> listPage(@Param("shopId") Long shopId,
                           @Param("categoryId") Long categoryId,
                           @Param("emotionTag") String emotionTag,
                           @Param("keyword") String keyword,
                           @Param("offset") int offset,
                           @Param("pageSize") int pageSize);

    @Select("<script>" +
            "SELECT COUNT(DISTINCT p.id) FROM t_product p " +
            "<if test='categoryId != null'>LEFT JOIN t_product_category pc ON pc.product_id = p.id</if> " +
            "WHERE p.shop_id = #{shopId} AND p.status = 1 AND p.deleted = 0 " +
            "<if test='categoryId != null'>AND (p.category_id = #{categoryId} OR pc.category_id = #{categoryId})</if> " +
            "<if test='keyword != null and keyword != \"\"'>AND p.name LIKE CONCAT('%',#{keyword},'%')</if> " +
            "<if test='emotionTag != null and emotionTag != \"\"'>AND FIND_IN_SET(#{emotionTag}, p.emotion_tags)</if></script>")
    long countPage(@Param("shopId") Long shopId,
                   @Param("categoryId") Long categoryId,
                   @Param("emotionTag") String emotionTag,
                   @Param("keyword") String keyword);

    int decrStock(@Param("productId") Long productId,
                  @Param("qty") int qty,
                  @Param("version") int version);

    int incrStock(@Param("productId") Long productId,
                  @Param("qty") int qty);

    long countLowStockByShop(@Param("shopId") Long shopId,
                             @Param("threshold") int threshold);

    long countAdminPage(@Param("shopId") Long shopId,
                        @Param("keyword") String keyword,
                        @Param("status") Integer status,
                        @Param("lowStock") Boolean lowStock,
                        @Param("threshold") int threshold);

    List<Product> listAdminPage(@Param("shopId") Long shopId,
                                @Param("keyword") String keyword,
                                @Param("status") Integer status,
                                @Param("lowStock") Boolean lowStock,
                                @Param("threshold") int threshold,
                                @Param("offset") int offset,
                                @Param("pageSize") int pageSize);

    int updateStock(@Param("id") Long id, @Param("shopId") Long shopId, @Param("stock") int stock);

    @Insert("INSERT INTO t_product (id, shop_id, category_id, name, image, description, healing_desc, price, stock, " +
            "sold_count, score_avg, emotion_tags, status, version, deleted, created_time, updated_time) " +
            "VALUES (#{p.id}, #{p.shopId}, #{p.categoryId}, #{p.name}, #{p.image}, #{p.description}, #{p.healingDesc}, " +
            "#{p.price}, #{p.stock}, 0, 0.00, #{p.emotionTags}, #{p.status}, 0, 0, NOW(3), NOW(3))")
    int insertProduct(@Param("p") Product product);

    @Update("UPDATE t_product SET name = #{p.name}, category_id = #{p.categoryId}, image = #{p.image}, " +
            "description = #{p.description}, healing_desc = #{p.healingDesc}, price = #{p.price}, stock = #{p.stock}, " +
            "emotion_tags = #{p.emotionTags}, status = #{p.status}, version = version + 1, updated_time = NOW(3) " +
            "WHERE id = #{p.id} AND shop_id = #{p.shopId} AND deleted = 0")
    int updateProduct(@Param("p") Product product);

    @Update("UPDATE t_product SET status = #{status}, version = version + 1, updated_time = NOW(3) " +
            "WHERE id = #{id} AND shop_id = #{shopId} AND deleted = 0")
    int updateStatus(@Param("id") Long id, @Param("shopId") Long shopId, @Param("status") int status);

    @Update("UPDATE t_product SET deleted = id, updated_time = NOW(3) " +
            "WHERE id = #{id} AND shop_id = #{shopId} AND deleted = 0")
    int softDelete(@Param("id") Long id, @Param("shopId") Long shopId);

    @Select("SELECT COUNT(*) FROM t_product WHERE shop_id = #{shopId} AND name = #{name} AND deleted = 0 " +
            "AND (#{excludeId} IS NULL OR id <> #{excludeId})")
    long countByName(@Param("shopId") Long shopId, @Param("name") String name, @Param("excludeId") Long excludeId);

    @Select("SELECT emotion_tag AS emotionTag, weight AS weight FROM t_product_emotion " +
            "WHERE product_id = #{productId} AND deleted = 0")
    List<java.util.Map<String, Object>> listEmotionWeights(@Param("productId") Long productId);

    @Update("UPDATE t_product_emotion SET deleted = id WHERE product_id = #{productId} AND deleted = 0")
    int deleteEmotions(@Param("productId") Long productId);

    @Insert("INSERT INTO t_product_emotion (id, product_id, shop_id, emotion_tag, weight, deleted, created_time, updated_time) " +
            "VALUES (#{id}, #{productId}, #{shopId}, #{tag}, #{weight}, 0, NOW(3), NOW(3))")
    int insertEmotion(@Param("id") Long id,
                      @Param("productId") Long productId,
                      @Param("shopId") Long shopId,
                      @Param("tag") String tag,
                      @Param("weight") int weight);
}